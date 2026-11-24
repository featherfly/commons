
/*
 * All rights Reserved, Designed By zhongj
 * @Description:
 * @author: zhongj
 * @date: 2024-05-16 02:41:16
 * @Copyright: 2024 www.featherfly.cn Inc. All rights reserved.
 */
package cn.featherfly.common.db.dialect;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import cn.featherfly.common.constant.Chars;
import cn.featherfly.common.db.builder.BuilderUtils;
import cn.featherfly.common.db.builder.model.SqlElement;
import cn.featherfly.common.lang.ArrayUtils;
import cn.featherfly.common.lang.Lang;
import cn.featherfly.common.lang.Str;
import cn.featherfly.common.operator.AggregateFunction;
import cn.featherfly.common.operator.ComparisonOperator;
import cn.featherfly.common.operator.ComparisonOperator.MatchStrategy;
import cn.featherfly.common.operator.DateFunction;
import cn.featherfly.common.operator.Function;

/**
 * abstract DML feature.
 *
 * @author zhongj
 * @param <D> the generic type
 */
public abstract class AbstractDMLFeature<D extends Dialect> implements DMLFeature {

    /** The dialect. */
    protected final D dialect;

    /** The auto increment insert. */
    protected AutoIncrementInsert autoIncrementInsert = AutoIncrementInsert.NULL_VALUE;

    /**
     * Instantiates a new abstract DML feature.
     *
     * @param dialect the dialect
     */
    protected AbstractDMLFeature(D dialect) {
        super();
        this.dialect = dialect;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String deleteFrom(String tableName, String tableAlias) {
        return BuilderUtils.link(dialect.getKeyword(Keywords.DELETE), dialect.getKeyword(Keywords.FROM),
            dialect.wrapName(tableName), Lang.isEmpty(tableAlias) ? null : dialect.wrapName(tableAlias));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String insert(String tableName, String pkColumnName, String[] columnNames, boolean autoIncrement) {
        StringBuilder sql = new StringBuilder();
        BuilderUtils.link(sql, dialect.getKeyword(Keywords.INSERT), dialect.getKeyword(Keywords.INTO),
            dialect.wrapName(tableName), Chars.PAREN_L);
        columnNames = insertColumns(sql, tableName, pkColumnName, columnNames, autoIncrement);
        sql.append(Chars.PAREN_R);
        BuilderUtils.link(sql, dialect.getKeyword(Keywords.VALUES), Chars.PAREN_L);
        insertValues(sql, tableName, pkColumnName, columnNames, autoIncrement);
        sql.deleteCharAt(sql.length() - 1).append(Chars.PAREN_R);
        return sql.toString();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String insertBatch(String tableName, String pkColumnName, String[] columnNames, int insertAmount,
        boolean autoIncrement) {
        StringBuilder sql = new StringBuilder();
        BuilderUtils.link(sql, dialect.getKeyword(Keywords.INSERT), dialect.getKeyword(Keywords.INTO),
            dialect.wrapName(tableName), Chars.PAREN_L);
        columnNames = insertColumns(sql, tableName, pkColumnName, columnNames, autoIncrement);
        sql.append(Chars.PAREN_R);

        BuilderUtils.link(sql, dialect.getKeyword(Keywords.VALUES), Chars.PAREN_L);
        insertValues(sql, tableName, pkColumnName, columnNames, autoIncrement);
        sql.deleteCharAt(sql.length() - 1).append(Chars.PAREN_R);
        for (int index = 1; index < insertAmount; index++) {
            sql.append(Chars.COMMA).append(Chars.PAREN_L);
            insertValues(sql, tableName, pkColumnName, columnNames, autoIncrement);
            sql.deleteCharAt(sql.length() - 1).append(Chars.PAREN_R);
        }
        return sql.toString();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String upsertBatch(String tableName, String pkColumnName, String[] columnNames, String[] uniqueColumns,
        int insertAmount, boolean autoIncrement) {
        String sql = insertBatch(tableName, pkColumnName, columnNames, insertAmount, autoIncrement);
        StringBuilder conflict = new StringBuilder();
        List<String> columns = ArrayUtils.toList(columnNames);
        for (String uc : uniqueColumns) {
            conflict.append(uc).append(",");
            if (ArrayUtils.contain(columnNames, uc)) {
                columns.remove(uc);
            }
        }
        if (conflict.length() > 0) {
            conflict.deleteCharAt(conflict.length() - 1);
            conflict.insert(0, "(");
            conflict.append(")");
        }
        sql = BuilderUtils.link(sql, dialect.getKeyword(Keywords.ON), dialect.getKeyword(Keywords.CONFLICT),
            conflict.toString(), dialect.getKeyword(Keywords.DO), dialect.getKeyword(Keywords.UPDATE),
            dialect.getKeyword(Keywords.SET));
        StringBuilder columnsSql = new StringBuilder();
        for (String columnName : columns) {
            BuilderUtils.link(columnsSql, Str.format("{0}={1}.{0},", dialect.wrapName(columnName),
                dialect.getKeyword(Keywords.EXCLUDED)));
        }

        if (columnsSql.length() > 0) {
            columnsSql.deleteCharAt(columnsSql.length() - 1);
        }
        return BuilderUtils.link(sql, columnsSql.toString());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String column(AggregateFunction aggregateFunction, boolean distinct, String tableAlias, String columnName,
        String columnAlias) {
        String column = columnName;
        if (!Chars.STAR.equals(columnName)) {
            column = dialect.wrapName(dialect.convertTableOrColumnName(columnName));
        }
        if (Lang.isNotEmpty(tableAlias) && !Chars.STAR.equals(columnName)) {
            column = tableAlias + Chars.DOT + column;
        }
        if (distinct) {
            column = dialect.getKeywords().distinct() + Chars.SPACE + column;
        }
        if (aggregateFunction != null) {
            column = dialect.getFunction(aggregateFunction) + Chars.PAREN_L + column + Chars.PAREN_R;
        }
        if (Lang.isNotEmpty(columnAlias)) {
            column = column + Chars.SPACE + dialect.wrapName(columnAlias);
        }
        return column;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String table(String tableName, String tableAlias) {
        String result = dialect.wrapName(dialect.convertTableOrColumnName(tableName));
        if (Lang.isNotEmpty(tableAlias)) {
            result = result + " " + dialect.wrapName(tableAlias);
        }
        return result;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String compareExpression(ComparisonOperator operator, String columnName, Object values, String tableAlias) {
        return compareExpression(operator, column(tableAlias, columnName), values);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String compareExpression(ComparisonOperator comparisonOperator, String name, Object values,
        MatchStrategy matchStrategy) {
        if (ComparisonOperator.IN == comparisonOperator || ComparisonOperator.NI == comparisonOperator) {
            return inOrNotInExpression(comparisonOperator == ComparisonOperator.IN, name, values, matchStrategy);
        } else if (ComparisonOperator.BA == comparisonOperator || ComparisonOperator.NBA == comparisonOperator) {
            return betweenOrNotBetweenExpression(comparisonOperator == ComparisonOperator.BA, name, values,
                matchStrategy);
        } else {
            if (ComparisonOperator.ISN == comparisonOperator) {
                return isNullOrNotIsNullExpression(values == null || (Boolean) values, name);
            } else if (ComparisonOperator.INN == comparisonOperator) {
                return isNullOrNotIsNullExpression(values != null && !(Boolean) values, name);
            } else {
                return compareExpression0(comparisonOperator, name, values, matchStrategy);
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String compareExpression(ComparisonOperator comparisonOperator, String name, SqlElement values,
        MatchStrategy matchStrategy) {
        switch (comparisonOperator) {
            case ISN:
            case INN:
                throw new DialectException(
                    Str.format("unspport for {} with {} ", values.getClass().getName(), comparisonOperator));
            default:
                break;
        }
        // FIXME 后续来处理between, not between
        return compareExpression0(comparisonOperator, name, values, matchStrategy);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String compareExpression(ComparisonOperator operator, String columnName, Object values, String tableAlias,
        MatchStrategy matchStrategy) {
        return compareExpression(operator, column(tableAlias, columnName), values, matchStrategy);
    }

    /**
     * Compare expression 0.
     *
     * @param comparisonOperator the comparison operator
     * @param columnName the column name
     * @param values the values
     * @param matchStrategy the match strategy
     * @return the string
     */
    protected abstract String compareExpression0(ComparisonOperator comparisonOperator, String columnName,
        Object values, MatchStrategy matchStrategy);

    /**
     * Compare expression 0.
     *
     * @param comparisonOperator the comparison operator
     * @param columnName the column name
     * @param values the values
     * @param matchStrategy the match strategy
     * @return the string
     */
    protected abstract String compareExpression0(ComparisonOperator comparisonOperator, String columnName,
        SqlElement values, MatchStrategy matchStrategy);

    /**
     * {@inheritDoc}
     */
    @Override
    public String isNullOrNotIsNullExpression(boolean isNull, String name) {
        StringBuilder condition = new StringBuilder();
        condition.append(name).append(Chars.SPACE);
        if (isNull) {
            condition.append(dialect.getOperator(ComparisonOperator.ISN));
        } else {
            condition.append(dialect.getOperator(ComparisonOperator.INN));
        }
        return condition.toString();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String betweenOrNotBetweenExpression(boolean isBetween, String name, Object value) {
        StringBuilder condition = new StringBuilder();
        condition.append(name).append(Chars.SPACE) //
            .append(!isBetween ? dialect.getKeyword(Keywords.NOT) + Chars.SPACE : "") //
            .append(dialect.getKeyword(Keywords.BETWEEN)).append(Chars.SPACE) //
            .append(Chars.QUESTION).append(Chars.SPACE) //
            .append(dialect.getKeyword(Keywords.AND)).append(Chars.SPACE) //
            .append(Chars.QUESTION);
        return condition.toString();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String betweenOrNotBetweenExpression(boolean isBetween, String name, SqlElement min, SqlElement max) {
        StringBuilder condition = new StringBuilder();
        condition.append(name).append(Chars.SPACE) //
            .append(!isBetween ? dialect.getKeyword(Keywords.NOT) + Chars.SPACE : "") //
            .append(dialect.getKeyword(Keywords.BETWEEN)).append(Chars.SPACE) //
            .append(min.toSql()).append(Chars.SPACE) //
            .append(dialect.getKeyword(Keywords.AND)).append(Chars.SPACE) //
            .append(max.toSql());
        return condition.toString();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String inOrNotInExpression(boolean isIn, String name, Object values) {
        StringBuilder condition = new StringBuilder();
        int length = 1;
        if (values != null) {
            if (values instanceof Collection) {
                length = ((Collection<?>) values).size();
            } else if (values.getClass().isArray()) {
                length = Array.getLength(values);
            }
        }
        condition.append(name).append(Chars.SPACE)
            .append(isIn ? dialect.getKeywords().in() : dialect.getKeywords().notIn()).append(" (");
        for (int i = 0; i < length; i++) {
            if (i > 0) {
                condition.append(Chars.COMMA);
            }
            condition.append(Chars.QUESTION);
        }
        condition.append(")");
        return condition.toString();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String column(boolean distinct, String tableAlias, String columnName,
        String columnAlias, Function function, Object... argus) {
        if (function == null) {
            throw new DialectException("function can not be null");
        }
        if (function instanceof AggregateFunction) {
            return column((AggregateFunction) function, distinct, tableAlias, columnName, columnAlias);
        }
        if (function instanceof DateFunction) {
            if (Chars.STAR.equals(columnName)) {
                throw new DialectException("function {} column name can not be *", function.name());
            }
            if (function.getParameterCount() != argus.length + 1) { // column name is one of arguments
                throw new DialectException("function {} parameter count is {}, but {} was be found", function.name(),
                    function.getParameterCount(), argus.length + 1);
            }
            return column(distinct, tableAlias, columnName, columnAlias, (DateFunction) function, argus);
        }
        // YUFEI_TODO 后续添加其他实现
        throw new DialectException("未实现的 function" + function.getClass().getName());
    }

    // ****************************************************************************************************************
    //
    // ****************************************************************************************************************

    /**
     * {@inheritDoc}
     */
    @Override
    public AutoIncrementInsert getAutoIncrementInsert() {
        return autoIncrementInsert;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setAutoIncrementInsert(AutoIncrementInsert autoIncrementInsert) {
        this.autoIncrementInsert = autoIncrementInsert;
    }

    /**
     * build sql for column with tableAlias and Date function.
     *
     * @param distinct the distinct
     * @param tableAlias the table alias
     * @param columnName the column name
     * @param columnAlias the column alias
     * @param function the function
     * @param argus the argus
     * @return the string
     */
    protected abstract String column(boolean distinct, String tableAlias, String columnName,
        String columnAlias, DateFunction function, Object... argus);

    /**
     * Insert columns.
     *
     * @param sql the sql
     * @param tableName the table name
     * @param pkColumnName the pk column name
     * @param columnNames the column names
     * @param autoIncrement the auto increment
     * @return real insert columns
     */
    protected String[] insertColumns(StringBuilder sql, String tableName, String pkColumnName, String[] columnNames,
        boolean autoIncrement) {
        columnNames = filterPrimaryKey(pkColumnName, columnNames, autoIncrement);
        if (Lang.isNotEmpty(columnNames)) {
            sql.append(dialect.wrapName(columnNames[0])).append(Chars.COMMA);
            for (int i = 1; i < columnNames.length; i++) {
                sql.append(Chars.SPACE).append(dialect.wrapName(columnNames[i])).append(Chars.COMMA);
            }
            sql.deleteCharAt(sql.length() - 1);
        }
        return columnNames;
    }

    /**
     * Insert values.
     *
     * @param ques the ques
     * @param tableName the table name
     * @param pkColumnName the pk column name
     * @param columnNames the column names
     * @param autoIncrement the auto increment
     */
    protected void insertValues(StringBuilder ques, String tableName, String pkColumnName, String[] columnNames,
        boolean autoIncrement) {
        if (Lang.isEmpty(columnNames)) {
            return;
        }
        if (pkColumnName == null) {
            ques.append(Chars.QUESTION).append(Chars.COMMA);
            for (int i = 1; i < columnNames.length; i++) {
                ques.append(Chars.SPACE).append(Chars.QUESTION).append(Chars.COMMA);
            }
            ques.deleteCharAt(ques.length() - 1).append(Chars.PAREN_R);
        } else {
            ques.append(getPkColumnValueForInsert(tableName, pkColumnName, columnNames[0], autoIncrement))
                .append(Chars.COMMA);
            for (int i = 1; i < columnNames.length; i++) {
                ques.append(Chars.SPACE)
                    .append(getPkColumnValueForInsert(tableName, pkColumnName, columnNames[i], autoIncrement))
                    .append(Chars.COMMA);
            }
            ques.deleteCharAt(ques.length() - 1).append(Chars.PAREN_R);
        }
    }

    private String getPkColumnValueForInsert(String tableName, String pkColumnName, String columnName,
        boolean autoIncrement) {
        if (pkColumnName.equals(columnName)) {
            // primary key
            return preparePrimaryKeyColumnForInsert(tableName, columnName, autoIncrement);
        } else {
            return Chars.QUESTION;
        }
    }

    /**
     * Filter columns.
     *
     * @param pkColumnName the pk column name
     * @param columnNames the column names
     * @param autoIncrement the auto increment
     * @return the filtered columns
     */
    protected String[] filterPrimaryKey(String pkColumnName, String[] columnNames, boolean autoIncrement) {
        if (autoIncrement && getAutoIncrementInsert() == AutoIncrementInsert.IGNORE_PRIMARY_KEY_COLUMN) {
            return Arrays.stream(columnNames)
                .filter(name -> !name.equals(pkColumnName))
                .toArray(String[]::new);
        }
        return columnNames;
    }

    /**
     * Prepare primary key column for insert.
     *
     * @param tableName the table name
     * @param columnName the column name
     * @param autoIncrement the auto increment
     * @return the string
     */
    protected String preparePrimaryKeyColumnForInsert(String tableName, String columnName,
        boolean autoIncrement) {
        if (autoIncrement && getAutoIncrementInsert() == AutoIncrementInsert.DEFAULT_PALCEHOLD) {
            return Keywords.DEFAULT.name();
        }
        return Chars.QUESTION;
    }

}
