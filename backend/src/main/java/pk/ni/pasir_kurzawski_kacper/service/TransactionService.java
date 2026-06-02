package pk.ni.pasir_kurzawski_kacper.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pk.ni.pasir_kurzawski_kacper.dto.BalanceDto;
import pk.ni.pasir_kurzawski_kacper.dto.TransactionDTO;
import pk.ni.pasir_kurzawski_kacper.model.Transaction;
import pk.ni.pasir_kurzawski_kacper.model.TransactionType;
import pk.ni.pasir_kurzawski_kacper.model.User;
import pk.ni.pasir_kurzawski_kacper.repository.TransactionRepository;
import pk.ni.pasir_kurzawski_kacper.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

    @Service
    public class TransactionService {

        private final TransactionRepository transactionRepository;
        private final UserRepository userRepository;

        public TransactionService(TransactionRepository transactionRepository, UserRepository userRepository) {
            this.transactionRepository = transactionRepository;
            this.userRepository = userRepository;
        }

        public List getAllTransactions() {
            User user = getCurrentUser();
            return transactionRepository.findAllByUser(user);
        }

        public Transaction getTransactionById(Long id) {
            Transaction transaction = transactionRepository.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Nie znaleziono transakcji o ID " + id));

            if (!transaction.getUser().getEmail().equals(getCurrentUser().getEmail())) {
                throw new AccessDeniedException("Nie masz dostępu do tej transakcji");
            }

            return transaction;
        }

        public Transaction createTransaction(TransactionDTO transactionDTO) {
            Transaction transaction = new Transaction();
            transaction.setAmount(transactionDTO.getAmount());
            transaction.setType(TransactionType.valueOf(transactionDTO.getType()));
            transaction.setTags(transactionDTO.getTags());
            transaction.setNotes(transactionDTO.getNotes());
            transaction.setUser(getCurrentUser());
            return transactionRepository.save(transaction);
        }

        public Transaction updateTransaction(Long id, TransactionDTO transactionDTO) {
            Transaction transaction = transactionRepository.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Nie znaleziono transakcji o ID " + id)); //

            if (!transaction.getUser().getEmail().equals(getCurrentUser().getEmail())) {
                throw new AccessDeniedException("Nie masz dostępu do tej transakcji");
            }

            transaction.setAmount(transactionDTO.getAmount());
            transaction.setType(TransactionType.valueOf(transactionDTO.getType()));
            transaction.setTags(transactionDTO.getTags());
            transaction.setNotes(transactionDTO.getNotes());

            return transactionRepository.save(transaction);
        }

        public void deleteTransaction(Long id) {
            Transaction transaction = transactionRepository.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Nie znaleziono transakcji o ID " + id));

            if (!transaction.getUser().getEmail().equals(getCurrentUser().getEmail())) {
                throw new AccessDeniedException("Nie masz dostępu do tej transakcji");
            }

            transactionRepository.delete(transaction);
        }

        public User getCurrentUser() {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || authentication.getName() == null) {
                throw new AccessDeniedException("Użytkownik nie jest uwierzytelniony");
            }
            String email = authentication.getName();
            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new EntityNotFoundException("Nie znaleziono zalogowanego użytkownika: " + email));
        }

        public BalanceDto getUserBalance(User user) {
            List<Transaction> userTransactions = transactionRepository.findByUser(user);

            double income = userTransactions.stream()
                    .filter(t -> t.getType() == pk.ni.pasir_kurzawski_kacper.model.TransactionType.INCOME)
                    .mapToDouble(Transaction::getAmount)
                    .sum();

            double expense = userTransactions.stream()
                    .filter(t -> t.getType() == pk.ni.pasir_kurzawski_kacper.model.TransactionType.EXPENSE)
                    .mapToDouble(Transaction::getAmount)
                    .sum();

            return new BalanceDto(income, expense, income - expense);
        }

        public BalanceDto getUserBalance(User user, Double days) {
            List<Transaction> userTransactions;
            if (days != null && days > 0) {
                java.time.LocalDateTime threshold = java.time.LocalDateTime.now().minusHours((long) (days * 24));
                userTransactions = transactionRepository.findAllByUserAndTimestampGreaterThanEqual(user, threshold);
            } else {
                userTransactions = transactionRepository.findByUser(user);
            }

            double income = userTransactions.stream()
                    .filter(t -> t.getType() == pk.ni.pasir_kurzawski_kacper.model.TransactionType.INCOME)
                    .mapToDouble(Transaction::getAmount).sum();

            double expense = userTransactions.stream()
                    .filter(t -> t.getType() == pk.ni.pasir_kurzawski_kacper.model.TransactionType.EXPENSE)
                    .mapToDouble(Transaction::getAmount).sum();

            return new BalanceDto(income, expense, income - expense);
        }
    }
