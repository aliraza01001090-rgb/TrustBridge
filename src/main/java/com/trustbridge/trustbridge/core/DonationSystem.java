package com.trustbridge.trustbridge.core;

import com.trustbridge.trustbridge.models.Campaign;
import java.util.ArrayList;
import java.util.List;

public class DonationSystem {
    private List<Campaign> campaigns;

    public DonationSystem() {
        this.campaigns = new ArrayList<>();

        // Accurate unique resource pathing routing strings for all recipients
        campaigns.add(new Campaign(
                "Abdul Hannan",
                "Medical Surgery Sponsoring",
                4500, 2100, 9, true,
                "Gold Tier Elite",
                "Requires immediate resource deployment backing for surgery procedures and post-op medication packages.",
                "/com/trustbridge/trustbridge/images/hannan.jpg"
        ));

        campaigns.add(new Campaign(
                "Mashood",
                "University Engineering Grant",
                3200, 450, 7, false,
                "Silver Compliance",
                "Seeking academic tuition support to safely finalize final semester software engineering project tracks.",
                "/com/trustbridge/trustbridge/images/mashood.jpg"
        ));

        // Fixed absolute path targeting for zain.jpg asset node explicitly
        campaigns.add(new Campaign(
                "Zain Ahmed",
                "Clean Water Pipeline Fund",
                6500, 5800, 10, true,
                "Platinum Tier",
                "Installing solar groundwater filtration machinery to support 40 family housing sectors cleanly.",
                "/com/trustbridge/trustbridge/images/zain.jpg"
        ));
    }

    public List<Campaign> getCampaigns() { return campaigns; }

    public void registerNewCampaignInstanceNode(Campaign campaign) {
        if (campaign != null) {
            campaigns.add(campaign);
        }
    }
}