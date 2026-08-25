// @vitest-environment jsdom

import { describe, expect, it } from "vitest";
import {
  buildFinanceReworkReturnQuery,
  formatFinanceReworkReturnMessage,
  getFinanceReworkReturnBadge,
  persistFinanceReworkReturnResult,
  readFinanceReworkReturnResult,
  readPersistedFinanceReworkReturnResult,
  clearPersistedFinanceReworkReturnResult
} from "./financeReworkReturn";

describe("financeReworkReturn helpers", () => {
  it("应把返工释放结果写入并读回会话存储", () => {
    clearPersistedFinanceReworkReturnResult();
    persistFinanceReworkReturnResult({
      orderNo: "SO-001",
      batchNo: "REC-LOT-02",
      releasedState: "RELEASED",
      releasedAvailableQty: "126.00",
      releasedPendingReworkNo: ""
    });
    expect(readPersistedFinanceReworkReturnResult()).toEqual({
      orderNo: "SO-001",
      batchNo: "REC-LOT-02",
      releasedState: "RELEASED",
      releasedAvailableQty: "126.00",
      releasedPendingReworkNo: ""
    });
  });

  it("应从 finance-rework 路由参数中解析返工释放结果", () => {
    expect(
      readFinanceReworkReturnResult({
        source: "finance-rework",
        orderNo: "SO-001",
        batchNo: "REC-LOT-02",
        releasedState: "PENDING",
        releasedAvailableQty: "118.00",
        releasedPendingReworkNo: "RW-002"
      })
    ).toEqual({
      orderNo: "SO-001",
      batchNo: "REC-LOT-02",
      releasedState: "PENDING",
      releasedAvailableQty: "118.00",
      releasedPendingReworkNo: "RW-002"
    });
  });

  it("非 finance-rework 来源不应返回释放结果", () => {
    expect(
      readFinanceReworkReturnResult({
        source: "delivery",
        batchNo: "REC-LOT-02",
        releasedState: "RELEASED"
      })
    ).toBeNull();
  });

  it("应构造返回理单页所需的返工释放结果查询参数", () => {
    expect(
      buildFinanceReworkReturnQuery({
        orderNo: "SO-001",
        taskNo: "PT-001",
        batchNo: "REC-LOT-02",
        releasedState: "RELEASED",
        releasedAvailableQty: "126.00",
        releasedPendingReworkNo: ""
      })
    ).toEqual({
      orderNo: "SO-001",
      taskNo: "PT-001",
      source: "finance-rework",
      batchNo: "REC-LOT-02",
      releasedState: "RELEASED",
      releasedAvailableQty: "126.00",
      releasedPendingReworkNo: ""
    });
  });

  it("应格式化已释放提示文案和徽标", () => {
    const result = {
      batchNo: "REC-LOT-02",
      releasedState: "RELEASED" as const,
      releasedAvailableQty: "126.00",
      releasedPendingReworkNo: ""
    };
    expect(formatFinanceReworkReturnMessage(result)).toBe("REC-LOT-02 已解除返工占用，当前可发数量 126.00。");
    expect(getFinanceReworkReturnBadge(result)).toEqual({
      label: "已释放",
      tone: "released"
    });
  });

  it("应格式化仍占用提示文案和徽标", () => {
    const result = {
      batchNo: "REC-LOT-02",
      releasedState: "PENDING" as const,
      releasedAvailableQty: "118.00",
      releasedPendingReworkNo: "RW-002"
    };
    expect(formatFinanceReworkReturnMessage(result)).toBe("REC-LOT-02 仍存在返工占用，待复核返工 RW-002，当前可发数量 118.00。");
    expect(getFinanceReworkReturnBadge(result)).toEqual({
      label: "仍占用",
      tone: "pending"
    });
  });

  it("当路由没有结果时应回退读取会话存储", () => {
    persistFinanceReworkReturnResult({
      orderNo: "SO-001",
      batchNo: "REC-LOT-03",
      releasedState: "PENDING",
      releasedAvailableQty: "118.00",
      releasedPendingReworkNo: "RW-002"
    });

    expect(readFinanceReworkReturnResult({ source: "finance-rework", orderNo: "SO-001" })).toEqual({
      orderNo: "SO-001",
      batchNo: "REC-LOT-03",
      releasedState: "PENDING",
      releasedAvailableQty: "118.00",
      releasedPendingReworkNo: "RW-002"
    });
  });

  it("上下文不匹配时不应恢复其他订单的返工释放结果", () => {
    persistFinanceReworkReturnResult({
      orderNo: "SO-001",
      batchNo: "REC-LOT-03",
      releasedState: "PENDING",
      releasedAvailableQty: "118.00",
      releasedPendingReworkNo: "RW-002"
    });

    expect(readFinanceReworkReturnResult({ source: "finance-rework", orderNo: "SO-002" })).toBeNull();
  });
});
