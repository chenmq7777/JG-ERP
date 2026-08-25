import { describe, expect, it } from "vitest";
import {
  buildLossReviewSubmission,
  buildTaskIssuanceSubmission
} from "./taskIssuanceForms";

describe("buildLossReviewSubmission", () => {
  it("允许生成核损耗登记载荷", () => {
    const submission = buildLossReviewSubmission({
      orderNo: "SO-001",
      lossRate: "0.08",
      note: "老板核损耗完成"
    });

    expect(submission.orderNo).toBe("SO-001");
    expect(submission.payload.lossRate).toBe("0.08");
    expect(submission.payload.note).toBe("老板核损耗完成");
  });

  it("要求填写核损耗备注", () => {
    expect(() =>
      buildLossReviewSubmission({
        orderNo: "SO-001",
        lossRate: "0.08",
        note: ""
      })
    ).toThrowError("请填写核损耗备注");
  });
});

describe("buildTaskIssuanceSubmission", () => {
  it("允许生成任务下达载荷", () => {
    const submission = buildTaskIssuanceSubmission({
      orderNo: "SO-001",
      lossRate: "0.08",
      lossReviewNo: "LR-001",
      instructionSheetNo: "INS-001",
      embryoDetailNo: "EMB-001",
      merchandiser: "跟单员甲",
      note: "老板确认后下达"
    });

    expect(submission.orderNo).toBe("SO-001");
    expect(submission.payload.instructionSheetNo).toBe("INS-001");
    expect(submission.payload.lossRate).toBe("0.08");
    expect(submission.payload.lossReviewNo).toBe("LR-001");
  });

  it("要求填写加工指示单号", () => {
    expect(() =>
      buildTaskIssuanceSubmission({
        orderNo: "SO-001",
        lossRate: "0.08",
        lossReviewNo: "",
        instructionSheetNo: "",
        embryoDetailNo: "EMB-001",
        merchandiser: "跟单员甲",
        note: "老板确认后下达"
      })
    ).toThrowError("请填写加工指示单号");
  });

  it("要求损耗率必须是大于等于 0 的数字", () => {
    expect(() =>
      buildTaskIssuanceSubmission({
        orderNo: "SO-001",
        lossRate: "-0.01",
        lossReviewNo: "",
        instructionSheetNo: "INS-001",
        embryoDetailNo: "EMB-001",
        merchandiser: "跟单员甲",
        note: "老板确认后下达"
      })
    ).toThrowError("损耗率必须是大于等于 0 的数字");
  });
});
