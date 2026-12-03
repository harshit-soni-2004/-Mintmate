package com.spendsense.testsupport;

import com.spendsense.account.FinancialAccount;
import com.spendsense.account.FinancialAccountRepository;
import com.spendsense.document.DocumentAccountType;
import com.spendsense.transaction.PaymentMethod;
import com.spendsense.transaction.Transaction;
import com.spendsense.transaction.TransactionCategory;
import com.spendsense.transaction.TransactionRepository;
import com.spendsense.transaction.TransactionSourceType;
import com.spendsense.transaction.TransactionType;
import com.spendsense.transaction.TransferDirection;
import com.spendsense.transaction.TransferMatchStatus;
import com.spendsense.user.User;
import com.spendsense.user.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Seeds isolated test data on clean databases (e.g., CI MySQL containers)
 * without touching pre-populated local databases, and cleans up seeded rows in @AfterEach.
 */
public class September2026TestSeedHelper {

    public static final LocalDate SEPT_START = LocalDate.of(2026, 9, 1);
    public static final LocalDate SEPT_END = LocalDate.of(2026, 9, 30);

    private final List<UUID> seededTransactionIds = new ArrayList<>();
    private final List<UUID> seededAccountIds = new ArrayList<>();
    private final List<UUID> seededUserIds = new ArrayList<>();

    public void ensureSeptember2026Dataset(UserRepository userRepository, TransactionRepository transactionRepository) {
        if (!transactionRepository.findByTransactionDateBetween(SEPT_START, SEPT_END).isEmpty()) {
            return;
        }

        User primaryUser = userRepository.findByEmail("iharshsoni@gmail.com").orElseGet(() -> {
            User u = userRepository.save(new User("iharshsoni@gmail.com", "seed-hash", "Harshit Soni", "Asia/Kolkata"));
            seededUserIds.add(u.getId());
            return u;
        });

        User secondaryUser = userRepository.findByEmail("sept-other@spendsense.local").orElseGet(() -> {
            User u = userRepository.save(new User("sept-other@spendsense.local", "seed-hash", "Secondary Seed User", "Asia/Kolkata"));
            seededUserIds.add(u.getId());
            return u;
        });

        List<Transaction> batch = new ArrayList<>(310);

        // Primary user (88 EXPENSE transactions: 65 OTHER requiresReview=true, 22 TRAVEL Rapido, 1 FOOD Blinkit)
        for (int i = 0; i < 65; i++) {
            batch.add(tx(primaryUser, "120.00", "UPI Merchant " + i, TransactionCategory.OTHER, true, LocalDate.of(2026, 9, (i % 28) + 1)));
        }
        for (int i = 0; i < 22; i++) {
            batch.add(tx(primaryUser, "140.00", "Rapido", TransactionCategory.TRAVEL, false, LocalDate.of(2026, 9, (i % 28) + 1)));
        }
        batch.add(tx(primaryUser, "350.00", "Blinkit", TransactionCategory.FOOD, false, LocalDate.of(2026, 9, 5)));

        // Secondary user (222 transactions: 44 TRAVEL [33 Rapido + 11 Uber], 7 FOOD [4 Blinkit + 3 Swiggy],
        // 167 OTHER, 1 BILLS, 1 SHOPPING, 1 ENTERTAINMENT, 1 HEALTH)
        for (int i = 0; i < 33; i++) {
            batch.add(tx(secondaryUser, "110.00", "Rapido", TransactionCategory.TRAVEL, false, LocalDate.of(2026, 9, (i % 28) + 1)));
        }
        for (int i = 0; i < 11; i++) {
            batch.add(tx(secondaryUser, "260.00", "Uber", TransactionCategory.TRAVEL, false, LocalDate.of(2026, 9, (i % 28) + 1)));
        }
        for (int i = 0; i < 4; i++) {
            batch.add(tx(secondaryUser, "420.00", "Blinkit", TransactionCategory.FOOD, false, LocalDate.of(2026, 9, (i % 28) + 1)));
        }
        for (int i = 0; i < 3; i++) {
            batch.add(tx(secondaryUser, "390.00", "Swiggy", TransactionCategory.FOOD, false, LocalDate.of(2026, 9, (i % 28) + 1)));
        }
        for (int i = 0; i < 167; i++) {
            batch.add(tx(secondaryUser, "150.00", "Misc Vendor " + i, TransactionCategory.OTHER, true, LocalDate.of(2026, 9, (i % 28) + 1)));
        }
        batch.add(tx(secondaryUser, "999.00", "Airtel Postpaid", TransactionCategory.BILLS, false, LocalDate.of(2026, 9, 10)));
        batch.add(tx(secondaryUser, "1499.00", "Amazon", TransactionCategory.SHOPPING, false, LocalDate.of(2026, 9, 12)));
        batch.add(tx(secondaryUser, "499.00", "Netflix", TransactionCategory.ENTERTAINMENT, false, LocalDate.of(2026, 9, 15)));
        batch.add(tx(secondaryUser, "650.00", "Apollo Pharmacy", TransactionCategory.HEALTH, false, LocalDate.of(2026, 9, 18)));

        List<Transaction> saved = transactionRepository.saveAll(batch);
        saved.forEach(t -> seededTransactionIds.add(t.getId()));
    }

    public void ensureXyzTransferDataset(
            UserRepository userRepository,
            FinancialAccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {
        if (userRepository.findByEmail("xyz@gmail.com").isPresent()) {
            return;
        }

        User xyzUser = userRepository.save(new User("xyz@gmail.com", "seed-hash", "XYZ Seed User", "Asia/Kolkata"));
        seededUserIds.add(xyzUser.getId());

        FinancialAccount hdfc = accountRepository.save(new FinancialAccount(
                xyzUser, "HDFC Savings", "HDFC Bank", DocumentAccountType.SAVINGS, "1234", "INR", true));
        FinancialAccount kotak = accountRepository.save(new FinancialAccount(
                xyzUser, "Kotak Savings", "Kotak Mahindra Bank", DocumentAccountType.SAVINGS, "5678", "INR", false));
        seededAccountIds.add(hdfc.getId());
        seededAccountIds.add(kotak.getId());

        List<String> utrs = List.of("659320375544", "659300374098", "660730457519");
        for (int i = 0; i < utrs.size(); i++) {
            String utr = utrs.get(i);
            LocalDate date = LocalDate.of(2026, 9, 5 + i);
            BigDecimal amount = BigDecimal.valueOf(5000 + i * 1000L);

            Transaction out = new Transaction(
                    xyzUser, amount, "SELF TRANSFER UTR " + utr, "Transfer to Kotak UTR " + utr,
                    TransactionCategory.OTHER, TransactionType.TRANSFER, PaymentMethod.BANK_TRANSFER,
                    date, null, null, null, null, false, null, null,
                    TransactionSourceType.STATEMENT_IMPORT, null, utr,
                    hdfc, TransferDirection.OUT, kotak, null, TransferMatchStatus.AUTO_MATCHED
            );
            Transaction in = new Transaction(
                    xyzUser, amount, "SELF TRANSFER UTR " + utr, "Transfer from HDFC UTR " + utr,
                    TransactionCategory.OTHER, TransactionType.TRANSFER, PaymentMethod.BANK_TRANSFER,
                    date, null, null, null, null, false, null, null,
                    TransactionSourceType.STATEMENT_IMPORT, null, utr,
                    kotak, TransferDirection.IN, hdfc, null, TransferMatchStatus.AUTO_MATCHED
            );

            out = transactionRepository.save(out);
            in = transactionRepository.save(in);
            out.setLinkedTransaction(in);
            in.setLinkedTransaction(out);
            transactionRepository.saveAll(List.of(out, in));

            seededTransactionIds.add(out.getId());
            seededTransactionIds.add(in.getId());
        }
    }

    public void cleanup(
            TransactionRepository transactionRepository,
            FinancialAccountRepository accountRepository,
            UserRepository userRepository
    ) {
        if (!seededTransactionIds.isEmpty()) {
            List<Transaction> txs = transactionRepository.findAllById(seededTransactionIds);
            txs.forEach(t -> t.setLinkedTransaction(null));
            transactionRepository.saveAll(txs);
            transactionRepository.deleteAllById(seededTransactionIds);
            seededTransactionIds.clear();
        }
        if (accountRepository != null && !seededAccountIds.isEmpty()) {
            accountRepository.deleteAllById(seededAccountIds);
            seededAccountIds.clear();
        }
        if (!seededUserIds.isEmpty()) {
            userRepository.deleteAllById(seededUserIds);
            seededUserIds.clear();
        }
    }

    private static Transaction tx(User user, String amount, String merchant, TransactionCategory category, boolean requiresReview, LocalDate date) {
        return new Transaction(
                user,
                new BigDecimal(amount),
                merchant,
                merchant + " UPI payment",
                category,
                TransactionType.EXPENSE,
                PaymentMethod.UPI,
                date,
                null,
                null,
                null,
                null,
                requiresReview,
                null,
                null
        );
    }
}
