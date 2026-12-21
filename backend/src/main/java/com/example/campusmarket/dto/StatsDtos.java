package com.example.campusmarket.dto;

import java.util.List;

/** 管理端统计看板数据 */
public final class StatsDtos {

    private StatsDtos() {
    }

    public record ChartItem(String name, long value) {
    }

    public record StatsVO(long userCount, long productCount, long orderCount,
                          long onSaleCount, long pendingAuditCount,
                          List<ChartItem> categoryStats,
                          List<ChartItem> productStatusStats,
                          List<ChartItem> orderStatusStats) {
    }
}
