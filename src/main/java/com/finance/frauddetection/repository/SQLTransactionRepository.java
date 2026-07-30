package com.finance.frauddetection.repository;

import com.finance.frauddetection.model.Transaction;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
@Repository
@Profile("JDBC")
public class SQLTransactionRepository implements ITransactionRepository
    {
        private final JdbcTemplate jdbcTemplate;
        private final RowMapper<Transaction> rowMapper = (rs,rowNum) -> new Transaction(
                rs.getInt("id"),
                rs.getInt("customer_id"),
                rs.getBigDecimal("amount"),
                rs.getString("txn_country"),
                rs.getTimestamp("txn_timeStamp") != null
                        ? rs.getTimestamp("txn_timeStamp").toLocalDateTime()
                        : null,
                rs.getString("status")

        );
        //private String Connection;

        public SQLTransactionRepository(JdbcTemplate jdbcTemplate)
        {
            this.jdbcTemplate = jdbcTemplate;
        }
        @Override
        public List<Transaction> findAll(){
            return jdbcTemplate.query("SELECT * FROM transactions ORDER BY txn_timeStamp DESC", rowMapper);
        }

        @Override
        public Transaction findById(int id) {
            return jdbcTemplate.queryForObject("SELECT * FROM transactions WHERE id=?", rowMapper, id);
        }
        @Override
        public int save(Transaction transaction) {
            KeyHolder keyHolder = new GeneratedKeyHolder();

            String sql = "INSERT INTO transactions (customer_id,amount,txn_country, txn_timeStamp,status)"+"VALUES(?,?,?,?,?)";
            jdbcTemplate.update(connection ->{
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1,transaction.getCustomerId());
                ps.setBigDecimal(2,transaction.getAmount());
                ps.setString(3,transaction.getTxnCountry());
                ps.setTimestamp(4, Timestamp.valueOf(transaction.getTxnTimestamp()));
                ps.setString(5,transaction.getStatus());
                return ps;
            },keyHolder);
            if (keyHolder.getKey() == null) {
                throw new IllegalStateException("Insert succeeded but no generated transaction id was returned");
            }
           return keyHolder.getKey().intValue();
        }

        @Override
        public void updateStatus(int id, String status) {
            String sql = "UPDATE transactions SET status = ? WHERE id = ?";
            jdbcTemplate.update(sql,status,id);

        }

    }

