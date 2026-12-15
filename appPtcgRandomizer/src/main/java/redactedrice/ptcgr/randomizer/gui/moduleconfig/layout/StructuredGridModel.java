package redactedrice.ptcgr.randomizer.gui.moduleconfig.layout;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import redactedrice.randomizer.lua.arguments.TupleEntry;
import redactedrice.randomizer.lua.arguments.TupleFieldDefinition;
import redactedrice.randomizer.lua.arguments.TypeDefinition;

// Pure data model for laying out a LIST/TABLE arguments value as a single flattened grid. One
// column per nesting level, one row per leaf entry, with a nested collection's own entries
// occupying a contiguous span of rows under its parent entry's remove/key cell. See
// StructuredGridPanel for the Swing renderer that turns this into a GridBagLayout.
//
// Values are tracked internally as "raw" entries - a List<Object> either way, where a LIST's
// raw entries are just its element values and a TABLE or LIST of tuples raw entries are
// pairs. This intentionally allows transient duplicate table keys (e.g. right after "+ Add",
// before the user renames the new key) - toPublic is where table duplicates are finally
// rejected.
public final class StructuredGridModel {
    private StructuredGridModel() {
    }

    public static boolean showsArrowColumn(TypeDefinition type) {
        return type.isTable();
    }

    public static boolean showsAddRow(TypeDefinition type) {
        return !type.hasFixedKeys();
    }

    // Counts key/value entry fields, remove buttons, and TABLE levels (each adds an
    // arrow column) required by a type's structured grid layout. This does not
    // count collection levels.
    public static LayoutControlCounts layoutControlCounts(TypeDefinition type) {
        if (type.isTuple()) {
            LayoutControlCounts field0Counts = layoutControlCounts(type.getTupleField(0).type());
            LayoutControlCounts field1Counts = layoutControlCounts(type.getTupleField(1).type());
            return new LayoutControlCounts(field0Counts.entryBoxes() + field1Counts.entryBoxes(),
                    field0Counts.removeButtons() + field1Counts.removeButtons(),
                    field0Counts.tableLevels() + field1Counts.tableLevels());
        }
        if (!type.isComplex()) {
            return new LayoutControlCounts(1, 0, 0);
        }
        if (type.isTable() && type.hasFixedKeys()) {
            return new LayoutControlCounts(type.getFixedKeys().size(), 0, 1);
        }
        TypeDefinition child = type.getCollectionValueType();
        if (type.hasPairRows()) {
            LayoutControlCounts childCounts = layoutControlCounts(child);
            int removeButtons = type.hasFixedKeys()
                    ? childCounts.removeButtons()
                    : 1 + childCounts.removeButtons();
            return new LayoutControlCounts(1 + childCounts.entryBoxes(), removeButtons,
                    1 + childCounts.tableLevels());
        }
        if (child.isComplex()) {
            LayoutControlCounts childCounts = layoutControlCounts(child);
            return new LayoutControlCounts(childCounts.entryBoxes(), 1 + childCounts.removeButtons(),
                    childCounts.tableLevels());
        }
        return new LayoutControlCounts(1, 1, 0);
    }

    // Total grid ActionsTableColumn a type needs. Content ActionsTableColumn first
    // then one trailing "remove" column on the right. TABLE levels add key/arrow
    // before the value/nested band. Nested LIST/TABLE levels add a separator column
    // before their inner band.
    public static int totalColumns(TypeDefinition type) {
        int contentColumns;
        TypeDefinition child = type.getCollectionValueType();
        if (type.hasPairRows()) {
            contentColumns = showsArrowColumn(type) ? 2 : 1;
        } else {
            contentColumns = 0;
        }
        if (child.isComplex()) {
            contentColumns += 1 + totalColumns(child);
        } else {
            contentColumns += 1;
        }
        int columns = contentColumns + 1;
        if (type.hasFixedKeys()) {
            columns -= 1;
        }
        return columns;
    }

    public static int removeColumn(int colOffset, TypeDefinition type) {
        if (type.hasFixedKeys()) {
            return colOffset + totalColumns(type);
        }
        return colOffset + totalColumns(type) - 1;
    }

    // Horizontal rules between entries and above "+ Add" appear only when this
    // level's elements or values are themselves LIST/TABLE - not for flat primitive
    // rows.
    public static boolean showsHorizontalSeparators(TypeDefinition type) {
        return type.getCollectionValueType().isComplex();
    }

    // Converts a public value (List for LIST, Map for TABLE) into the internal raw
    // shape used for structural bookkeeping, recursing into nested LIST/TABLE
    // values.
    public static List<Object> toRaw(TypeDefinition type, Object publicValue) {
        List<Object> raw = new ArrayList<>();
        if (type.isList()) {
            TypeDefinition elementType = type.getElementType();
            List<?> list = publicValue instanceof List<?> l ? l : List.of();
            if (elementType.isTuple()) {
                TupleFieldDefinition field0 = elementType.getTupleField(0);
                TupleFieldDefinition field1 = elementType.getTupleField(1);
                TypeDefinition tailType = field1.type();
                for (Object element : list) {
                    if (!(element instanceof Map<?, ?> entryMap)) {
                        continue;
                    }
                    Object head = entryMap.get(field0.name());
                    Object tail = entryMap.get(field1.name());
                    raw.add(new RawEntry(head,
                            tailType.isComplex() ? toRaw(tailType, tail) : tail));
                }
            } else {
                for (Object element : list) {
                    raw.add(elementType.isComplex() ? toRaw(elementType, element) : element);
                }
            }
        } else if (type.isTable()) {
            TypeDefinition valueType = type.getValueType();
            Map<?, ?> map = publicValue instanceof Map<?, ?> m ? m : Map.of();
            if (type.hasFixedKeys()) {
                for (String key : type.getFixedKeys()) {
                    Object value;
                    if (type.isFixedValue(key)) {
                        value = type.getFixedValues().get(key);
                    } else {
                        value = map.get(key);
                        if (value == null) {
                            value = defaultLeafValue(valueType);
                        }
                    }
                    raw.add(new RawEntry(key,
                            valueType.isComplex() ? toRaw(valueType, value) : value));
                }
            } else {
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    Object value = entry.getValue();
                    raw.add(new RawEntry(entry.getKey(),
                            valueType.isComplex() ? toRaw(valueType, value) : value));
                }
            }
        }
        return raw;
    }

    private static Object defaultLeafValue(TypeDefinition type) {
        return switch (type.getBaseType()) {
            case STRING -> "";
            case INTEGER -> 0;
            case DOUBLE -> 0.0;
            case BOOLEAN -> Boolean.FALSE;
            default -> null;
        };
    }

    // Converts internal raw entries back into the public shape (List/Map), throwing
    // if a TABLE level ended up with duplicate keys.
    public static Object toPublic(TypeDefinition type, List<Object> rawEntries) {
        if (type.isTable()) {
            TypeDefinition valueType = type.getValueType();
            LinkedHashMap<Object, Object> result = new LinkedHashMap<>();
            for (Object rawEntry : rawEntries) {
                RawEntry pair = (RawEntry) rawEntry;
                Object key = pair.key();
                if (key == null || (key instanceof String str && str.isBlank())) {
                    throw new IllegalArgumentException("Table key cannot be empty.");
                }
                if (result.containsKey(key)) {
                    throw new IllegalArgumentException("Duplicate table key: " + key);
                }
                String fixedKey = String.valueOf(key);
                Object value = type.isFixedValue(fixedKey)
                        ? type.getFixedValues().get(fixedKey)
                        : toPublicValue(valueType, pair.value());
                result.put(key, value);
            }
            return result;
        }
        TypeDefinition elementType = type.getElementType();
        List<Object> result = new ArrayList<>();
        if (type.isList() && elementType.isTuple()) {
            TypeDefinition headType = elementType.getTupleField(0).type();
            TypeDefinition tailType = elementType.getTupleField(1).type();
            for (Object rawEntry : rawEntries) {
                RawEntry pair = (RawEntry) rawEntry;
                if (pair.key() == null) {
                    throw new IllegalArgumentException(
                            "Tuple field '" + elementType.getTupleField(0).name()
                                    + "' cannot be empty.");
                }
                Object head = toPublicValue(headType, pair.key());
                Object tail = toPublicValue(tailType, pair.value());
                result.add(TupleEntry.of(elementType.getTupleFields(), head, tail));
            }
            return result;
        }
        for (Object rawEntry : rawEntries) {
            result.add(toPublicValue(elementType, rawEntry));
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private static Object toPublicValue(TypeDefinition childType, Object rawValue) {
        return childType.isComplex() ? toPublic(childType, (List<Object>) rawValue) : rawValue;
    }

    // Total grid rows a collection occupies once rendered. Every entry's own rows,
    // optional separator rows between siblings and above "+ Add" when this level
    // holds nested LIST/TABLE values and one trailing "+ Add" row.
    public static int rowCount(TypeDefinition type, List<Object> rawEntries) {
        TypeDefinition childType = type.getCollectionValueType();
        int rows = 0;
        for (Object rawEntry : rawEntries) {
            Object childValue = type.hasPairRows() ? ((RawEntry) rawEntry).value() : rawEntry;
            rows += entryRowCount(childType, childValue);
        }
        if (showsHorizontalSeparators(type)) {
            if (rawEntries.size() > 1) {
                rows += rawEntries.size() - 1;
            }
            if (!rawEntries.isEmpty()) {
                rows += 1;
            }
        }
        return rows + (showsAddRow(type) ? 1 : 0);
    }

    // Grid rows a single LIST element / TABLE value occupies - 1 for a scalar/enum
    // leaf, or however many rows its own nested collection needs (including its "+
    // Add" row).
    @SuppressWarnings("unchecked")
    public static int entryRowCount(TypeDefinition childType, Object childValue) {
        if (childType.isComplex()) {
            return rowCount(childType, (List<Object>) childValue);
        }
        return 1;
    }
}
