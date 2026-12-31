package com.fraudguard;
import java.math.BigDecimal;
import java.util.List;

public class Dtos {
  public record Register(String name, String email, String password, String homeCity) {}
  public record Login(String email, String password) {}
  public record AuthResponse(String token, String role, String name) {}
  public record CreateTxn(Long accountId, BigDecimal amount, String category, String location, Boolean simulateFailure) {}
  public record StatusReq(String status) {}
  public record InvestigationReq(Long alertId, String notes, String outcome) {}
  public record CreateUser(String name, String email, String password, String role) {}
  public record AlertView(FraudAlert alert, RiskAssessment assessment, List<Investigation> investigations) {}
  public record TxnDetail(Transaction transaction, TransactionFeature features, List<RiskAssessment> assessments) {}
}
