
package cn.featherfly.common.db.model;

import java.sql.JDBCType;
import java.sql.SQLType;

import cn.featherfly.common.db.Table;

/**
 * The Class ReadonlyColumn.
 *
 * @author zhongj
 */
public class ReadonlyColumn extends AbstractColumn {

    /**
     * Instantiates a new readonly column.
     *
     * @param name the name
     * @param sqlType the sql type
     * @param typeName the type name
     * @param size the size
     * @param remark the remark
     * @param defaultValue the default value
     * @param nullable the nullable
     * @param columnIndex the column index
     * @param primaryKey the primary key
     * @param decimalDigits the decimal digits
     * @param autoincrement the autoincrement
     * @param unique the unique
     * @param insertable the insertable
     * @param updatable the updatable
     * @param table the table
     */
    public ReadonlyColumn(String name, SQLType sqlType, String typeName, int size, String remark, String defaultValue,
        boolean nullable, int columnIndex, boolean primaryKey, int decimalDigits, boolean autoincrement,
        boolean unique, boolean insertable, boolean updatable,
        Table table) {
        this(name, sqlType, sqlType.getVendorTypeNumber(), typeName, size, remark, defaultValue, nullable, columnIndex,
            primaryKey, decimalDigits, autoincrement, unique, insertable, updatable, table);
    }

    /**
     * Instantiates a new readonly column.
     *
     * @param name the name
     * @param type the type
     * @param typeName the type name
     * @param size the size
     * @param remark the remark
     * @param defaultValue the default value
     * @param nullable the nullable
     * @param columnIndex the column index
     * @param primaryKey the primary key
     * @param decimalDigits the decimal digits
     * @param autoincrement the autoincrement
     * @param unique the unique
     * @param insertable the insertable
     * @param updatable the updatable
     * @param table the table
     */
    public ReadonlyColumn(String name, int type, String typeName, int size, String remark, String defaultValue,
        boolean nullable, int columnIndex, boolean primaryKey, int decimalDigits, boolean autoincrement,
        boolean unique, boolean insertable, boolean updatable,
        Table table) {
        this(name, JDBCType.valueOf(type), type, typeName, size, remark, defaultValue, nullable, columnIndex,
            primaryKey, decimalDigits, autoincrement, unique, insertable, updatable, table);
    }

    /**
     * Instantiates a new readonly column.
     *
     * @param name the name
     * @param sqlType the sql type
     * @param type the type
     * @param typeName the type name
     * @param size the size
     * @param remark the remark
     * @param defaultValue the default value
     * @param nullable the nullable
     * @param columnIndex the column index
     * @param primaryKey the primary key
     * @param decimalDigits the decimal digits
     * @param autoincrement the autoincrement
     * @param unique the unique
     * @param insertable the insertable
     * @param updatable the updatable
     * @param table the table
     */
    public ReadonlyColumn(String name, SQLType sqlType, int type, String typeName, int size, String remark,
        String defaultValue, boolean nullable, int columnIndex, boolean primaryKey, int decimalDigits,
        boolean autoincrement, boolean unique, boolean insertable, boolean updatable, Table table) {
        super();
        this.name = name;
        this.sqlType = sqlType;
        this.type = type;
        this.typeName = typeName;
        this.size = size;
        this.remark = remark;
        this.defaultValue = defaultValue;
        this.nullable = nullable;
        this.columnIndex = columnIndex;
        this.primaryKey = primaryKey;
        this.decimalDigits = decimalDigits;
        this.autoincrement = autoincrement;
        this.unique = unique;
        this.insertable = insertable;
        this.updatable = updatable;
        this.table = table;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        public String name;

        private SQLType sqlType;

        private int type;

        private String typeName;

        private int size;

        private String remark = "";

        private String defaultValue;

        private boolean nullable = true;

        private int columnIndex;

        private boolean primaryKey;

        private int decimalDigits;

        private boolean autoincrement;

        private boolean unique;

        private boolean insertable = true;

        private boolean updatable = true;

        /** The table. */
        private Table table;

        private Builder() {

        }

        public ReadonlyColumn build() {
            return new ReadonlyColumn(name, sqlType, type, typeName, size, remark, defaultValue, nullable, columnIndex,
                primaryKey, decimalDigits, autoincrement, unique, insertable, updatable, table);
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder type(SQLType type) {
            sqlType = type;
            this.type = type.getVendorTypeNumber();
            return this;
        }

        public Builder type(int type) {
            this.type = type;
            sqlType = JDBCType.valueOf(type);
            return this;
        }

        public Builder typeName(String typeName) {
            this.typeName = typeName;
            return this;
        }

        public Builder size(int size) {
            this.size = size;
            return this;
        }

        public Builder remark(String remark) {
            this.remark = remark;
            return this;
        }

        public Builder defaultValue(String defaultValue) {
            this.defaultValue = defaultValue;
            return this;
        }

        public Builder nullable(boolean nullable) {
            this.nullable = nullable;
            return this;
        }

        public Builder columnIndex(int columnIndex) {
            this.columnIndex = columnIndex;
            return this;
        }

        public Builder primaryKey(boolean primaryKey) {
            this.primaryKey = primaryKey;
            return this;
        }

        public Builder decimalDigits(int decimalDigits) {
            this.decimalDigits = decimalDigits;
            return this;
        }

        public Builder autoincrement(boolean autoincrement) {
            this.autoincrement = autoincrement;
            return this;
        }

        public Builder unique(boolean unique) {
            this.unique = unique;
            return this;
        }

        public Builder insertable(boolean insertable) {
            this.insertable = insertable;
            return this;
        }

        public Builder updatable(boolean updatable) {
            this.updatable = updatable;
            return this;
        }

        public Builder table(Table table) {
            this.table = table;
            return this;
        }
    }
}
