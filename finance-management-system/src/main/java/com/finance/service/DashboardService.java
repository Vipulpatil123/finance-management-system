package com.finance.service;

import com.finance.dto.DashboardResponse;
import com.finance.entity.RecordType;
import com.finance.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final FinancialRecordRepository recordRepository;

    public DashboardResponse getDashboardSummary() {
        log.info("Fetching dashboard summary for aggregated records");

        BigDecimal totalIncome = recordRepository.sumAmountByType(RecordType.INCOME);
        BigDecimal totalExpense = recordRepository.sumAmountByType(RecordType.EXPENSE);

        if (totalIncome == null)
            totalIncome = BigDecimal.ZERO;
        if (totalExpense == null)
            totalExpense = BigDecimal.ZERO;

        BigDecimal balance = totalIncome.subtract(totalExpense);

        log.info("Dashboard fetched successfully. Total Income: {}, Total Expense: {}, Balance: {}", totalIncome,
                totalExpense, balance);

        return DashboardResponse.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .balance(balance)
                .build();
    }
}
