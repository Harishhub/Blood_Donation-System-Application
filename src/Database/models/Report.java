package database.models;

import java.sql.Date;

public class Report {
    private int id;
    private String reportType;    // e.g., "Donation Summary", "Request Summary", "Inventory Report"
    private Date generatedDate;   // Date the report was generated
    private String period;        // e.g., "Weekly", "Monthly", "Custom"
    private String summary;       // Brief summary or key metrics (e.g., "Total Donations: 50")

    public Report() {}

    public Report(int id, String reportType, Date generatedDate, String period, String summary) {
        this.id = id;
        this.reportType = reportType;
        this.generatedDate = generatedDate;
        this.period = period;
        this.summary = summary;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }
    public Date getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(Date generatedDate) { this.generatedDate = generatedDate; }
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}