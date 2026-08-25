import { describe, expect, it } from "vitest";
import { buildProductionProcessSubmission } from "./productionForm";

describe("buildProductionProcessSubmission", () => {
  it("允许加工费为 0 的工序上报", () => {
    const submission = buildProductionProcessSubmission({
      taskNo: "PT-001",
      processType: "DYEING",
      finishingSubProcess: "",
      outsourceFactory: "绍兴染厂",
      batchNo: "DYE-001",
      inputQty: "108",
      outputQty: "100",
      processingFee: "0",
      note: "染色免加工费"
    });

    expect(submission.taskNo).toBe("PT-001");
    expect(submission.payload.outsourceFactory).toBe("绍兴染厂");
    expect(submission.payload.batchNo).toBe("DYE-001");
    expect(submission.payload.processingFee).toBe("0");
  });

  it("要求填写外协工厂", () => {
    expect(() =>
      buildProductionProcessSubmission({
        taskNo: "PT-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: " ",
        batchNo: "DYE-001",
        inputQty: "108",
        outputQty: "100",
        processingFee: "380.5",
        note: "染色"
      })
    ).toThrowError("请填写外协工厂");
  });

  it("要求填写缸号", () => {
    expect(() =>
      buildProductionProcessSubmission({
        taskNo: "PT-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "绍兴染厂",
        batchNo: " ",
        inputQty: "108",
        outputQty: "100",
        processingFee: "380.5",
        note: "染色"
      })
    ).toThrowError("请填写缸号");
  });

  it("要求后整理必须选择子工序", () => {
    expect(() =>
      buildProductionProcessSubmission({
        taskNo: "PT-001",
        processType: "FINISHING",
        finishingSubProcess: "",
        outsourceFactory: "宏顺后整",
        batchNo: "DYE-001",
        inputQty: "108",
        outputQty: "100",
        processingFee: "380.5",
        note: "后整理"
      })
    ).toThrowError("请选择后整理子工序");
  });
});
