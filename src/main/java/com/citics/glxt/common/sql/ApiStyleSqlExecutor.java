package com.citics.glxt.common.sql;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.JdbcUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Executes dynamic SQL through JdbcTemplate, following glxt-api /execute style.
 */
@Component
public class ApiStyleSqlExecutor {

    private static final Object[] EMPTY_PARAMETERS = new Object[0];

    @Resource
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<LinkedHashMap<String, Object>> rowMapper = new OriginalCaseColumnMapRowMapper();

    public List<LinkedHashMap<String, Object>> selectArrayAsc(String sql) {
        return jdbcTemplate.query(sql, rowMapper, EMPTY_PARAMETERS);
    }

    public Long selectLong(String sql) {
        return jdbcTemplate.query(sql, rs -> {
            if (!rs.next()) {
                return null;
            }
            Object value = JdbcUtils.getResultSetValue(rs, 1);
            if (value == null) {
                return null;
            }
            if (value instanceof Number) {
                return ((Number) value).longValue();
            }
            return Long.valueOf(String.valueOf(value));
        }, EMPTY_PARAMETERS);
    }

    private static class OriginalCaseColumnMapRowMapper implements RowMapper<LinkedHashMap<String, Object>> {

        @Override
        public LinkedHashMap<String, Object> mapRow(ResultSet rs, int rowNum) throws SQLException {
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            LinkedHashMap<String, Object> map = new LinkedHashMap<>(columnCount);

            for (int i = 1; i <= columnCount; i++) {
                map.put(metaData.getColumnLabel(i), JdbcUtils.getResultSetValue(rs, i));
            }

            return map;
        }
    }
}
