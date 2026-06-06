package com.trustbridge.trustbridge.models;

public class Campaign {
    private String recipientName;
    private String causeSummary;
    private double fundingTargetUSD;
    private double fundingCurrentUSD;
    private int internalVerificationCounter;
    private boolean structuralAuditFlag;
    private String structuralTierLevelString;
    private String detailedBioPayloadText;
    private String localAssetResourcePath;

    public Campaign(String recipientName, String causeSummary, double fundingTargetUSD, double fundingCurrentUSD, int internalVerificationCounter, boolean structuralAuditFlag, String structuralTierLevelString, String detailedBioPayloadText, String localAssetResourcePath) {
        this.recipientName = recipientName;
        this.causeSummary = causeSummary;
        this.fundingTargetUSD = fundingTargetUSD;
        this.fundingCurrentUSD = fundingCurrentUSD;
        this.internalVerificationCounter = internalVerificationCounter;
        this.structuralAuditFlag = structuralAuditFlag;
        this.structuralTierLevelString = structuralTierLevelString;
        this.detailedBioPayloadText = detailedBioPayloadText;
        this.localAssetResourcePath = localAssetResourcePath;
    }

    public String getTitle() { return recipientName; }
    public String getDescription() { return causeSummary; }
    public String getVerificationTierLevelString() { return structuralTierLevelString; }
    public String getExpandedLongDescriptionTextBioPayload() { return detailedBioPayloadText; }
    public String getImageResourcePath() { return localAssetResourcePath; }

    public double getTargetAmount(String currency, double rate) { return fundingTargetUSD * rate; }
    public double getCurrentAmount(String currency, double rate) { return fundingCurrentUSD * rate; }

    public double getProgress() {
        if (fundingTargetUSD <= 0) return 0.0;
        return Math.min(1.0, fundingCurrentUSD / fundingTargetUSD);
    }

    public int calculateTrustScore() {
        int score = 60;
        score += Math.min(20, internalVerificationCounter * 3);
        if (structuralAuditFlag) score += 20;
        return Math.min(100, score);
    }

    public void addDonation(double amountUSD) {
        this.fundingCurrentUSD += amountUSD;
    }
}