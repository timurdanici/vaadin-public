package com.example.model.enums;

import com.example.ui.security.BugFormContext;
import com.example.ui.security.BugFormPolicy;

public enum UserRole {

    DEV {
        @Override
        public BugFormPolicy apply(BugFormContext ctx) {
            return BugFormPolicy.devPolicy(ctx);
        }
    },

    QA {
        @Override
        public BugFormPolicy apply(BugFormContext ctx) {
            return BugFormPolicy.qaPolicy(ctx);
        }
    },

    TEAM_LEAD {
        @Override
        public BugFormPolicy apply(BugFormContext ctx) {
            return BugFormPolicy.teamLeadPolicy(ctx);
        }
    },

    MANAGER {
        @Override
        public BugFormPolicy apply(BugFormContext ctx) {
            return BugFormPolicy.managerPolicy(ctx);
        }
    };

    public abstract BugFormPolicy apply(BugFormContext context);
}