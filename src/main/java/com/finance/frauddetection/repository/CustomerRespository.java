package com.finance.frauddetection.repository;

import com.finance.frauddetection.model.Customer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class CustomerRespository {
    private JdbcTemplate jdbcTemplate;
    private RowMapper<Customer> rowMapper= (rs, rowNum) ->
            new Customer(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("accountNumber"),
                    rs.getString("registeredCountry")
            );
    public CustomerRespository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }
//    private List<Customer> customers = new ArrayList<>();
//    public CustomerRespository() {
//        customers.add(new Customer(1, "Rahul Sharma", "ACC1001", "India"));
//        customers.add(new Customer(2, "Priya Verma", "ACC1002", "India"));
//        customers.add(new Customer(3, "John Smith", "ACC1003", "USA"));
//    }
    public List<Customer> getCustomers() {
        return jdbcTemplate.query(
                "Select * From customers",rowMapper
        );
    }
    public Customer getCustomerById(int id) {
        return jdbcTemplate.queryForObject("Select * FROM customers WHERE id = ?",rowMapper,id);
    }
}