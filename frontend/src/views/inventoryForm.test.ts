import { describe, expect, it } from "vitest";
import {
  buildInboundFromQualityInspectionSubmission,
  buildInventoryInboundSubmission,
  buildQualityInspectionSubmission
} from "./inventoryForm";

describe("buildInventoryInboundSubmission", () => {
  it("允许生成质检入库载荷", () => {
    const submission = buildInventoryInboundSubmission({
      taskNo: "PT-001",
      warehouseCode: "WH-FG",
      batchNo: "BATCH-001",
      receivedQty: "60",
      passedQty: "55",
      failedQty: "5",
      unitCost: "24"
    });

    expect(submission.taskNo).toBe("PT-001");
    expect(submission.payload.batchNo).toBe("BATCH-001");
    expect(submission.payload.passedQty).toBe("55");
  });

  it("要求质检数量必须和收货数量一致", () => {
    expect(() =>
      buildInventoryInboundSubmission({
        taskNo: "PT-001",
        warehouseCode: "WH-FG",
        batchNo: "BATCH-001",
        receivedQty: "60",
        passedQty: "50",
        failedQty: "5",
        unitCost: "24"
      })
    ).toThrowError("合格数量与不合格数量之和必须等于收货数量");
  });

  it("要求填写仓库编码", () => {
    expect(() =>
      buildInventoryInboundSubmission({
        taskNo: "PT-001",
        warehouseCode: "",
        batchNo: "BATCH-001",
        receivedQty: "60",
        passedQty: "55",
        failedQty: "5",
        unitCost: "24"
      })
    ).toThrowError("请填写仓库编码");
  });

  it("允许先生成质检记录载荷", () => {
    const submission = buildQualityInspectionSubmission({
      taskNo: "PT-001",
      warehouseCode: "WH-FG",
      receivedQty: "60",
      passedQty: "55",
      failedQty: "5"
    });

    expect(submission.taskNo).toBe("PT-001");
    expect(submission.payload.receivedQty).toBe("60");
    expect(submission.payload.failedQty).toBe("5");
  });

  it("允许从质检记录生成正式入库载荷", () => {
    const submission = buildInboundFromQualityInspectionSubmission({
      inspectionNo: "QC-001",
      batchNo: "BATCH-001",
      unitCost: "24"
    });

    expect(submission.inspectionNo).toBe("QC-001");
    expect(submission.payload.batchNo).toBe("BATCH-001");
  });

  it("要求填写质检记录号后才能入库", () => {
    expect(() =>
      buildInboundFromQualityInspectionSubmission({
        inspectionNo: "",
        batchNo: "BATCH-001",
        unitCost: "24"
      })
    ).toThrowError("请填写质检记录");
  });
});
