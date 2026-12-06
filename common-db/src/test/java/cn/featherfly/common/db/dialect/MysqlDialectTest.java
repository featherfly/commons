
package cn.featherfly.common.db.dialect;

import static org.testng.Assert.assertEquals;

import java.lang.reflect.Field;

import org.testng.annotations.Test;

import cn.featherfly.common.db.dialect.DMLFeature.AutoIncrementInsert;
import cn.featherfly.common.lang.ClassUtils;

/**
 * MysqlDialectTest.
 *
 * @author zhongj
 */
public class MysqlDialectTest extends DialectTest {

    /**
     * Instantiates a new mysql dialect test.
     */
    public MysqlDialectTest() {
        super();
        dialect = Dialects.mysql();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testCreateDatabase() {
        String database = "db_test";
        String sql = dialect.ddl().createDataBase(database);
        assertEquals(sql, "CREATE DATABASE `db_test`;");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testDrop() {
        String sql = dialect.ddl().dropDataBase(database);
        assertEquals(sql, "DROP DATABASE `db_test`;");

        sql = dialect.ddl().dropTable(table);
        assertEquals(sql, "DROP TABLE `user`;");

        sql = dialect.ddl().dropTable(database, table);
        assertEquals(sql, "DROP TABLE `db_test`.`user`;");

        sql = dialect.ddl().dropView(view);
        assertEquals(sql, "DROP VIEW `user_view`;");

        sql = dialect.ddl().dropView(database, view);
        assertEquals(sql, "DROP VIEW `db_test`.`user_view`;");

        sql = dialect.ddl().dropView(database, view, true);
        assertEquals(sql, "DROP VIEW IF EXISTS `db_test`.`user_view`;");

        sql = dialect.ddl().dropIndex(table, index);
        assertEquals(sql, "DROP INDEX `username_uq` ON `user`;");

        sql = dialect.ddl().dropIndex(database, table, index);
        assertEquals(sql, "DROP INDEX `db_test`.`username_uq` ON `db_test`.`user`;");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testDropIfExists() {
        String sql = dialect.ddl().dropDataBase(database, true);
        assertEquals(sql, "DROP DATABASE IF EXISTS `db_test`;");

        sql = dialect.ddl().dropTable(table, true);
        assertEquals(sql, "DROP TABLE IF EXISTS `user`;");

        sql = dialect.ddl().dropTable(database, table, true);
        assertEquals(sql, "DROP TABLE IF EXISTS `db_test`.`user`;");

        sql = dialect.ddl().dropIndex(table, index, true);
        assertEquals(sql, "DROP INDEX IF EXISTS `username_uq` ON `user`;");

        sql = dialect.ddl().dropIndex(database, table, index, true);
        assertEquals(sql, "DROP INDEX IF EXISTS `db_test`.`username_uq` ON `db_test`.`user`;");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testCreateTable() {
        String sql = dialect.ddl().createTable(getTableModel());
        System.out.println(sql);
        String s = "CREATE TABLE `db_test`.`user` (\n" + " `id` INT NOT NULL AUTO_INCREMENT COMMENT 'id主键',\n"
            + " `name` VARCHAR(255) NOT NULL COMMENT 'name名称',\n"
            + " `money` DECIMAL(11,2) NOT NULL COMMENT 'money金额',\n"
            + " `state` TINYINT NOT NULL DEFAULT '0' COMMENT 'state状态：0禁用，1启用',\n"
            + " `descp` VARCHAR(255) COMMENT 'descp描述',\n" + " PRIMARY KEY (`id`)\n" + " ) COMMENT 'user用户表';";
        assertEquals(sql, s);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testCreateTableMulitiKey() {
        String sql = dialect.ddl().createTable(getMultiKeyTableModel());
        System.out.println(sql);
        String s = "CREATE TABLE `user_role` (\n" + " `user_id` INT NOT NULL COMMENT 'user id',\n"
            + " `role_id` INT NOT NULL COMMENT 'role id',\n" + " `descp` VARCHAR(255) COMMENT 'descp描述',\n"
            + " PRIMARY KEY (`user_id`,`role_id`)\n" + " ) COMMENT 'user role 关系表';";
        assertEquals(sql, s);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testAlterTableDropColumn() {
        String sql = dialect.ddl().alterTableDropColumn(table, getColumnModels());
        System.out.println(sql);
        String s = "ALTER TABLE `user`\n" + " DROP COLUMN `user_id`,\n" + " DROP COLUMN `role_id`,\n"
            + " DROP COLUMN `descp`;";
        assertEquals(sql, s);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testAlterTableAddColumns() {
        String sql = dialect.ddl().alterTableAddColumn(table, getColumnModels());
        System.out.println(sql);
        String s = "ALTER TABLE `user`\n" + " ADD COLUMN `user_id` INT NOT NULL COMMENT 'user id',\n"
            + " ADD COLUMN `role_id` INT NOT NULL COMMENT 'role id',\n"
            + " ADD COLUMN `descp` VARCHAR(255) COMMENT 'descp描述';";
        assertEquals(sql, s);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testAlterTableModifyColumns() {
        String sql = dialect.ddl().alterTableModifyColumn("user_info", getModifyColumnModels());
        System.out.println(sql);
        String s = "ALTER TABLE `user_info`\n" + " MODIFY COLUMN `descp` VARCHAR(222) COMMENT 'descp',\n"
            + " MODIFY COLUMN `province` VARCHAR(222) COMMENT '省',\n"
            + " MODIFY COLUMN `city` VARCHAR(222) COMMENT '市',\n"
            + " MODIFY COLUMN `district` VARCHAR(222) COMMENT '区';";
        assertEquals(sql, s);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testBuildInsertBatchSql() {
        String sql = null;

        sql = dialect.dml().insertBatch("user", new String[] { "id", "name", "descp" }, 1);
        assertEquals(sql, "INSERT INTO `user` (`id`, `name`, `descp`) VALUES (?, ?, ?)");

        sql = dialect.dml().insertBatch("user", new String[] { "id", "name", "descp" }, 2);
        assertEquals(sql, "INSERT INTO `user` (`id`, `name`, `descp`) VALUES (?, ?, ?),(?, ?, ?)");

        sql = dialect.dml().insertBatch("user", new String[] { "id", "name", "descp" }, 3);
        assertEquals(sql, "INSERT INTO `user` (`id`, `name`, `descp`) VALUES (?, ?, ?),(?, ?, ?),(?, ?, ?)");

        sql = dialect.dml().insertBatch("user", new String[] { "id", "name", "descp" }, 5);
        assertEquals(sql,
            "INSERT INTO `user` (`id`, `name`, `descp`) VALUES (?, ?, ?),(?, ?, ?),(?, ?, ?),(?, ?, ?),(?, ?, ?)");

        // ----------------------------------------------------------------------------------------------------------------

        dialect.dml().setAutoIncrementInsert(AutoIncrementInsert.IGNORE_PRIMARY_KEY_COLUMN);
        sql = dialect.dml().insertBatch("user", "id", new String[] { "id", "name", "descp" }, 1, true);
        assertEquals(sql, "INSERT INTO `user` (`name`, `descp`) VALUES (?, ?)");

        sql = dialect.dml().insertBatch("user", "id", new String[] { "id", "name", "descp" }, 2, true);
        assertEquals(sql, "INSERT INTO `user` (`name`, `descp`) VALUES (?, ?),(?, ?)");

        sql = dialect.dml().insertBatch("user", "id", new String[] { "id", "name", "descp" }, 3, true);
        assertEquals(sql, "INSERT INTO `user` (`name`, `descp`) VALUES (?, ?),(?, ?),(?, ?)");

        sql = dialect.dml().insertBatch("user", "id", new String[] { "id", "name", "descp" }, 5, true);
        assertEquals(sql, "INSERT INTO `user` (`name`, `descp`) VALUES (?, ?),(?, ?),(?, ?),(?, ?),(?, ?)");

        // ----------------------------------------------------------------------------------------------------------------

        dialect.dml().setAutoIncrementInsert(AutoIncrementInsert.DEFAULT_PALCEHOLD);
        sql = dialect.dml().insertBatch("user", "id", new String[] { "id", "name", "descp" }, 1, true);
        assertEquals(sql, "INSERT INTO `user` (`id`, `name`, `descp`) VALUES (DEFAULT, ?, ?)");

        sql = dialect.dml().insertBatch("user", "id", new String[] { "id", "name", "descp" }, 2, true);
        assertEquals(sql, "INSERT INTO `user` (`id`, `name`, `descp`) VALUES (DEFAULT, ?, ?),(DEFAULT, ?, ?)");

        sql = dialect.dml().insertBatch("user", "id", new String[] { "id", "name", "descp" }, 3, true);
        assertEquals(sql,
            "INSERT INTO `user` (`id`, `name`, `descp`) VALUES (DEFAULT, ?, ?),(DEFAULT, ?, ?),(DEFAULT, ?, ?)");

        sql = dialect.dml().insertBatch("user", "id", new String[] { "id", "name", "descp" }, 5, true);
        assertEquals(sql,
            "INSERT INTO `user` (`id`, `name`, `descp`) VALUES (DEFAULT, ?, ?),(DEFAULT, ?, ?),(DEFAULT, ?, ?),(DEFAULT, ?, ?),(DEFAULT, ?, ?)");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testPaginationSql() {
        String pageNamedParamSql = dialect.getPaginationSql("select * from user", 11, 10);
        System.out.println(pageNamedParamSql);
        assertEquals(pageNamedParamSql, "select * from user LIMIT ?,?");

        pageNamedParamSql = dialect.getPaginationSql("select * from user where id > ?", 11, 10);
        System.out.println(pageNamedParamSql);
        assertEquals(pageNamedParamSql, "select * from user where id > ? LIMIT ?,?");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testParamNamedPaginationSql() {
        String pageNamedParamSql = dialect.getNamedParamPaginationSql("select * from user", 11, 10);
        System.out.println(pageNamedParamSql);
        assertEquals(pageNamedParamSql, "select * from user LIMIT :dialect_paging_start,:dialect_paging_limit");

        pageNamedParamSql = dialect.getNamedParamPaginationSql("select * from user", 0, 10);
        System.out.println(pageNamedParamSql);
        assertEquals(pageNamedParamSql, "select * from user LIMIT :dialect_paging_limit");

        pageNamedParamSql = dialect.getNamedParamPaginationSql("select * from user where id > ?", 11, 10);
        System.out.println(pageNamedParamSql);
        assertEquals(pageNamedParamSql,
            "select * from user where id > ? LIMIT :dialect_paging_start,:dialect_paging_limit");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testCreateIndex() {
        String sql = dialect.ddl().createIndex(table, index, new String[] { "user_id" });
        assertEquals(sql, "CREATE INDEX username_uq ON `user`(`user_id`);");

        sql = dialect.ddl().createIndex(table, index, new String[] { "user_id", "role_id" });
        assertEquals(sql, "CREATE INDEX username_uq ON `user`(`user_id`,`role_id`);");

        sql = dialect.ddl().createIndex(table, index, new String[] { "user_id" }, true);
        assertEquals(sql, "CREATE UNIQUE INDEX username_uq ON `user`(`user_id`);");
    }

    private void setAliasForInsert(boolean value) {
        Field field = ClassUtils.getField(dialect.dml().getClass(), "aliasForUpsert");
        field.setAccessible(true);
        try {
            field.set(dialect.dml(), value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testUpsert() {
        String sql = dialect.dml().upsert("user", new String[] { "id", "name", "age" }, "id", true);
        System.out.println(sql);
        assertEquals(sql,
            "INSERT INTO `user` (`id`, `name`, `age`) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `age` = VALUES(`age`)");

        sql = dialect.dml().upsert("user", new String[] { "id", "name", "age" }, "id", true);
        System.out.println(sql);
        assertEquals(sql,
            "INSERT INTO `user` (`id`, `name`, `age`) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `age` = VALUES(`age`)");

        // ****************************************************************************************************************

        setAliasForInsert(true);

        sql = dialect.dml().upsert("user", new String[] { "id", "name", "age" }, "id", true);
        System.out.println(sql);
        assertEquals(sql,
            "INSERT INTO `user` (`id`, `name`, `age`) VALUES (?, ?, ?) AS new ON DUPLICATE KEY UPDATE `name` = new.`name`, `age` = new.`age`");

        setAliasForInsert(false);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testUpsertBatch() {
        String sql = dialect.dml().upsertBatch("user", new String[] { "id", "name", "age" }, "id", 2, true);
        System.out.println(sql);
        assertEquals(sql,
            "INSERT INTO `user` (`id`, `name`, `age`) VALUES (?, ?, ?),(?, ?, ?) ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `age` = VALUES(`age`)");

        // ****************************************************************************************************************

        setAliasForInsert(true);

        sql = dialect.dml().upsertBatch("user", new String[] { "id", "name", "age" }, "id", 2, true);
        System.out.println(sql);
        assertEquals(sql,
            "INSERT INTO `user` (`id`, `name`, `age`) VALUES (?, ?, ?),(?, ?, ?) AS new ON DUPLICATE KEY UPDATE `name` = new.`name`, `age` = new.`age`");

        setAliasForInsert(false);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testInsert() {
        String sql = dialect.dml().insert("user", new String[] { "id", "name", "age" });
        System.out.println(sql);
        assertEquals(sql, "INSERT INTO `user` (`id`, `name`, `age`) VALUES (?, ?, ?)");

        sql = dialect.dml().insert("user", "id", new String[] { "id", "name", "age" }, true);
        System.out.println(sql);
        assertEquals(sql, "INSERT INTO `user` (`id`, `name`, `age`) VALUES (?, ?, ?)");

        dialect.dml().setAutoIncrementInsert(AutoIncrementInsert.IGNORE_PRIMARY_KEY_COLUMN);
        sql = dialect.dml().insert("user", "id", new String[] { "id", "name", "age" }, true);
        System.out.println(sql);
        assertEquals(sql, "INSERT INTO `user` (`name`, `age`) VALUES (?, ?)");

        dialect.dml().setAutoIncrementInsert(AutoIncrementInsert.DEFAULT_PALCEHOLD);
        sql = dialect.dml().insert("user", "id", new String[] { "id", "name", "age" }, true);
        System.out.println(sql);
        assertEquals(sql, "INSERT INTO `user` (`id`, `name`, `age`) VALUES (DEFAULT, ?, ?)");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testInsertBatch() {
        String sql = dialect.dml().insertBatch("user", new String[] { "id", "name", "age" }, 2);
        System.out.println(sql);
        assertEquals(sql, "INSERT INTO `user` (`id`, `name`, `age`) VALUES (?, ?, ?),(?, ?, ?)");

        sql = dialect.dml().insertBatch("user", "id", new String[] { "id", "name", "age" }, 2, true);
        System.out.println(sql);
        assertEquals(sql, "INSERT INTO `user` (`id`, `name`, `age`) VALUES (?, ?, ?),(?, ?, ?)");

        dialect.dml().setAutoIncrementInsert(AutoIncrementInsert.IGNORE_PRIMARY_KEY_COLUMN);
        sql = dialect.dml().insertBatch("user", "id", new String[] { "id", "name", "age" }, 2, true);
        System.out.println(sql);
        assertEquals(sql, "INSERT INTO `user` (`name`, `age`) VALUES (?, ?),(?, ?)");

        dialect.dml().setAutoIncrementInsert(AutoIncrementInsert.DEFAULT_PALCEHOLD);
        sql = dialect.dml().insertBatch("user", "id", new String[] { "id", "name", "age" }, 2, true);
        System.out.println(sql);
        assertEquals(sql, "INSERT INTO `user` (`id`, `name`, `age`) VALUES (DEFAULT, ?, ?),(DEFAULT, ?, ?)");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Test
    void testDeleteFrom() {
        String sql = dialect.dml().deleteFrom("user");
        System.out.println(sql);
        assertEquals(sql, "DELETE FROM `user`");

        sql = dialect.dml().deleteFrom("user", "u");
        System.out.println(sql);
        assertEquals(sql, "DELETE `u` FROM `user` `u`");
    }
}
