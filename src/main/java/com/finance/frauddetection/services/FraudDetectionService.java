package com.finance.frauddetection.services;

import com.finance.frauddetection.model.Customer;
import com.finance.frauddetection.model.Transaction;
import com.finance.frauddetection.repository.CustomerRespository;
import com.finance.frauddetection.repository.ITransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class FraudDetectionService {
    private ITransactionRepository transactionRepository;
    private CustomerRespository customerRespository;
    public FraudDetectionService(ITransactionRepository transactionRepository,
                                 CustomerRespository customerRespository) {
        this.transactionRepository = transactionRepository;
        this.customerRespository = customerRespository;
    }

    public List<Transaction> getAllTransactions(){
        return transactionRepository.findAll();
    }
    // getTransactionById()
    public Transaction getTransactionById(int id){
        return transactionRepository.findById(id);
    }

    public Transaction processTransaction(Transaction transaction){
        if (transaction.getAmount() == null) {
            throw new IllegalArgumentException("amount is required");
        }
        if (transaction.getTxnCountry() == null || transaction.getTxnCountry().isBlank()) {
            throw new IllegalArgumentException("txnCountry is required");
        }
        if (transaction.getTxnTimestamp() == null) {
            transaction.setTxnTimestamp(LocalDateTime.now());
        }
        if (transaction.getStatus() == null || transaction.getStatus().isBlank()) {
            transaction.setStatus("PENDING");
        }

        int newGeneratedIdTxn =  transactionRepository.save(transaction);
        transaction.setId(newGeneratedIdTxn);

        List<String> reasons = new ArrayList<>();
        // FraudDetection
        // 1. Rule -  High Amount if()
        int riskScore = 0;
        if(transaction.getAmount().compareTo(new BigDecimal(100000))> 0){
            reasons.add("High transaction amount Rs. (" + transaction.getAmount() + ")" );
            riskScore +=40;
        }
        //2. Rule - Odd Hours
        int hour = transaction.getTxnTimestamp().getHour();
        if(hour>=0 && hour<5){
            reasons.add("Transaction made during odd hours (" + hour + ":00)" );
            riskScore +=20;
        }
        //3. Location Mismatch
        Customer customer = customerRespository.getCustomerById(transaction.getCustomerId());

        if(customer != null && !customer.getRegisteredCountry().equalsIgnoreCase(transaction.getTxnCountry())){
            reasons.add("Customer country mismatched - " + transaction.getTxnCountry()  );
            riskScore +=30;
        }

        if(!reasons.isEmpty()){
            // update transaction status as FLAGGED
            transactionRepository.updateStatus(transaction.getId(),"FLAGGED");
            transaction.setStatus("FLAGGED");
            //
        }else{
            // update transaction status as SUCCESS
            transactionRepository.updateStatus(transaction.getId(),"SUCCESS");
            transaction.setStatus("SUCCESS");
        }
        return transaction;
    }
}