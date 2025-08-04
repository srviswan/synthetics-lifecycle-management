package com.synthetics.equityswap.tradecapture.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ReferenceDataService {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    public List<String> getSymbols(String query) {
        try {
            String sql = "SELECT DISTINCT symbol FROM reference_symbols WHERE active = true";
            if (query != null && !query.trim().isEmpty()) {
                sql += " AND symbol ILIKE ? ORDER BY symbol LIMIT 50";
                return jdbcTemplate.queryForList(sql, String.class, "%" + query + "%");
            } else {
                sql += " ORDER BY symbol LIMIT 50";
                return jdbcTemplate.queryForList(sql, String.class);
            }
        } catch (Exception e) {
            // Fallback to static data if table doesn't exist
            return Arrays.asList("AAPL", "GOOGL", "MSFT", "AMZN", "TSLA", "META", "NVDA", "NFLX", "ADBE", "CRM");
        }
    }
    
    public List<String> getClients(String query) {
        try {
            String sql = "SELECT DISTINCT client_id FROM reference_clients WHERE active = true";
            if (query != null && !query.trim().isEmpty()) {
                sql += " AND client_id ILIKE ? ORDER BY client_id LIMIT 50";
                return jdbcTemplate.queryForList(sql, String.class, "%" + query + "%");
            } else {
                sql += " ORDER BY client_id LIMIT 50";
                return jdbcTemplate.queryForList(sql, String.class);
            }
        } catch (Exception e) {
            // Fallback to static data if table doesn't exist
            return Arrays.asList("XYZ", "ABC", "DEF", "GHI", "JKL", "MNO", "PQR", "STU", "VWX", "YZA");
        }
    }
    
    public List<String> getMarkets(String query) {
        try {
            String sql = "SELECT DISTINCT market_code FROM reference_markets WHERE active = true";
            if (query != null && !query.trim().isEmpty()) {
                sql += " AND market_code ILIKE ? ORDER BY market_code LIMIT 50";
                return jdbcTemplate.queryForList(sql, String.class, "%" + query + "%");
            } else {
                sql += " ORDER BY market_code LIMIT 50";
                return jdbcTemplate.queryForList(sql, String.class);
            }
        } catch (Exception e) {
            // Fallback to static data if table doesn't exist
            return Arrays.asList("US", "EU", "UK", "JP", "AU", "CA", "CH", "SG", "HK", "IN");
        }
    }
    
    public List<String> getCurrencies(String query) {
        try {
            String sql = "SELECT DISTINCT currency_code FROM reference_currencies WHERE active = true";
            if (query != null && !query.trim().isEmpty()) {
                sql += " AND currency_code ILIKE ? ORDER BY currency_code LIMIT 50";
                return jdbcTemplate.queryForList(sql, String.class, "%" + query + "%");
            } else {
                sql += " ORDER BY currency_code LIMIT 50";
                return jdbcTemplate.queryForList(sql, String.class);
            }
        } catch (Exception e) {
            // Fallback to static data if table doesn't exist
            return Arrays.asList("USD", "EUR", "GBP", "JPY", "AUD", "CAD", "CHF", "SGD", "HKD", "INR");
        }
    }
    
    public List<String> getCounterparties(String query) {
        try {
            String sql = "SELECT DISTINCT counterparty_id FROM reference_counterparties WHERE active = true";
            if (query != null && !query.trim().isEmpty()) {
                sql += " AND counterparty_id ILIKE ? ORDER BY counterparty_id LIMIT 50";
                return jdbcTemplate.queryForList(sql, String.class, "%" + query + "%");
            } else {
                sql += " ORDER BY counterparty_id LIMIT 50";
                return jdbcTemplate.queryForList(sql, String.class);
            }
        } catch (Exception e) {
            // Fallback to static data if table doesn't exist
            return Arrays.asList("CP001", "CP002", "CP003", "CP004", "CP005", "CP006", "CP007", "CP008", "CP009", "CP010");
        }
    }
    
    public Map<String, Object> getAllReferenceData() {
        Map<String, Object> allData = new HashMap<>();
        allData.put("symbols", getSymbols(null));
        allData.put("clients", getClients(null));
        allData.put("markets", getMarkets(null));
        allData.put("currencies", getCurrencies(null));
        allData.put("counterparties", getCounterparties(null));
        allData.put("riskLevels", Arrays.asList("LOW", "MEDIUM", "HIGH", "CRITICAL"));
        allData.put("tradeSides", Arrays.asList("BUY", "SELL"));
        return allData;
    }
} 