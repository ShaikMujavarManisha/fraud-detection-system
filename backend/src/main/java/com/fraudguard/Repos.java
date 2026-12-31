package com.fraudguard;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.*;

interface UserRepo extends JpaRepository<User, Long> { Optional<User> findByEmail(String e); }
interface AccountRepo extends JpaRepository<Account, Long> { List<Account> findByUser(User u); }
interface TransactionRepo extends JpaRepository<Transaction, Long> {
  List<Transaction> findByAccountAndCreatedAtBeforeOrderByCreatedAtDesc(Account a, LocalDateTime before);
  List<Transaction> findByAccountUserOrderByCreatedAtDesc(User u);
  List<Transaction> findAllByOrderByCreatedAtDesc();
  List<Transaction> findByFraudStatus(String s);
  long countByFraudStatus(String s);
}
interface FeatureRepo extends JpaRepository<TransactionFeature, Long> { Optional<TransactionFeature> findByTransaction(Transaction t); }
interface AssessmentRepo extends JpaRepository<RiskAssessment, Long> { List<RiskAssessment> findByTransactionOrderByCreatedAtDesc(Transaction t); }
interface AlertRepo extends JpaRepository<FraudAlert, Long> {
  Optional<FraudAlert> findByTransaction(Transaction t);
  List<FraudAlert> findAllByOrderByCreatedAtDesc();
  List<FraudAlert> findByStatusOrderByCreatedAtDesc(String s);
  List<FraudAlert> findByTransactionAccountUser(User u);
  long countByStatus(String s);
}
interface InvestigationRepo extends JpaRepository<Investigation, Long> { List<Investigation> findByAlertOrderByCreatedAtDesc(FraudAlert a); }
interface AuditRepo extends JpaRepository<AuditLog, Long> { List<AuditLog> findTop100ByOrderByCreatedAtDesc(); }
