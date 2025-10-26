package ru.netology.ProductOrderService.repository;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class ProductRepository {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final String getProductNameSql;

    public ProductRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
        this.getProductNameSql = read("query.sql");
    }

    public List<String> getProductName(String name) {
        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("name", name);

        return namedParameterJdbcTemplate.queryForList(getProductNameSql, parameters, String.class);
    }

    private static String read(String scriptFileName) {
        try (InputStream is = new ClassPathResource(scriptFileName).getInputStream();
             BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(is))) {
            return bufferedReader.lines().collect(Collectors.joining("\n"));
        } catch (IOException e) {
            throw new RuntimeException("Не удалось прочитать SQL-скрипт: " + scriptFileName, e);
        }
    }

    public void insertInitialData() {
        String insertCustomersSql = "INSERT INTO CUSTOMERS (name, surname, age, phone_number) VALUES (:name, :surname, :age, :phone_number)";
        String insertOrdersSql = "INSERT INTO ORDERS (date, customer_id, product_name, amount) VALUES (:date, :customer_id, :product_name, :amount)";

        MapSqlParameterSource alexeyParams = new MapSqlParameterSource()
                .addValue("name", "Alexey")
                .addValue("surname", "Ivanov")
                .addValue("age", 30)
                .addValue("phone_number", "1234567890");
        namedParameterJdbcTemplate.update(insertCustomersSql, alexeyParams);

        MapSqlParameterSource ivanParams = new MapSqlParameterSource()
                .addValue("name", "Ivan")
                .addValue("surname", "Petrov")
                .addValue("age", 25)
                .addValue("phone_number", "0987654321");
        namedParameterJdbcTemplate.update(insertCustomersSql, ivanParams);

        MapSqlParameterSource alexeyOrder1Params = new MapSqlParameterSource()
                .addValue("date", java.sql.Date.valueOf("2023-01-15"))
                .addValue("customer_id", 1)
                .addValue("product_name", "Laptop")
                .addValue("amount", 1);
        namedParameterJdbcTemplate.update(insertOrdersSql, alexeyOrder1Params);

        MapSqlParameterSource alexeyOrder2Params = new MapSqlParameterSource()
                .addValue("date", java.sql.Date.valueOf("2023-02-20"))
                .addValue("customer_id", 1)
                .addValue("product_name", "Mouse")
                .addValue("amount", 2);
        namedParameterJdbcTemplate.update(insertOrdersSql, alexeyOrder2Params);

        MapSqlParameterSource ivanOrderParams = new MapSqlParameterSource()
                .addValue("date", java.sql.Date.valueOf("2023-03-01"))
                .addValue("customer_id", 2)
                .addValue("product_name", "Keyboard")
                .addValue("amount", 1);
        namedParameterJdbcTemplate.update(insertOrdersSql, ivanOrderParams);

        System.out.println("Тестовые данные успешно добавлены.");
    }
}