package com.routemate.model;

public class Report {
    private int reportId;
    private int reporterId;
    private String reporterName;
    private int reportedUserId;
    private String reportedUserName;
    private String reason;
    private String status;

    public Report(int reportId, int reporterId, String reporterName,
                  int reportedUserId, String reportedUserName, String reason, String status) {
        this.reportId = reportId;
        this.reporterId = reporterId;
        this.reporterName = reporterName;
        this.reportedUserId = reportedUserId;
        this.reportedUserName = reportedUserName;
        this.reason = reason;
        this.status = status;
    }

    public int getReportId() { return reportId; }
    public int getReporterId() { return reporterId; }
    public String getReporterName() { return reporterName; }
    public int getReportedUserId() { return reportedUserId; }
    public String getReportedUserName() { return reportedUserName; }
    public String getReason() { return reason; }
    public String getStatus() { return status; }
}
