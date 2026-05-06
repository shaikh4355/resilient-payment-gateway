package org.demo;

import com.sun.net.httpserver.Authenticator;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PaymentService {
    private AccountRepository accountRepository;
    private PaymentTransactionRepository paymentTransactionRepository;

    public PaymentService(AccountRepository accountRepository, PaymentTransactionRepository paymentTransactionRepository){
        this.accountRepository = accountRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
    }

    public Account findPersonById(long personId){
        return accountRepository.findByIdForUpdate(personId)
                .orElseThrow(()-> new AccountNotFoundException("Sorry we could not find a user with id "+ personId));
    }
    @Transactional
    public PaymentTransaction transferMoney(long senderId, long receiverId, BigDecimal amount, String idempotencyKey){
        // 1. Idempotency Check: Did we already process this exact request?
        Optional<PaymentTransaction> existingTransaction = paymentTransactionRepository.findByIdempotencyKey(idempotencyKey);
        if (existingTransaction.isPresent()) {
            System.out.println("Duplicate request detected! Returning original receipt.");
            return existingTransaction.get();
        }


        Account sender = findPersonById(senderId);
        Account receiver = findPersonById(receiverId);

        BigDecimal senderBalance = sender.getBalance();
        BigDecimal receiverBalance = receiver.getBalance();
        if(senderBalance.compareTo(amount)>=0){
            BigDecimal updatedSenderBalance = senderBalance.subtract(amount);
            BigDecimal updatedReceiverBalance = receiverBalance.add(amount);

            sender.setBalance(updatedSenderBalance);
            receiver.setBalance(updatedReceiverBalance);

            Status status = Status.SUCCESS;
            LocalDateTime timestamp = LocalDateTime.now();

            String receiptId = java.util.UUID.randomUUID().toString();
            PaymentTransaction receipt =  new PaymentTransaction(receiptId,idempotencyKey, receiverId, senderId, amount, status, timestamp);
            return paymentTransactionRepository.save(receipt);
        }else{
            throw new InsufficientBalanceException("Insufficient balance for transaction");
        }
    }

}
