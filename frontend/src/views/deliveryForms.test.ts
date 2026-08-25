import { describe, expect, it } from "vitest";
import {
  completeDeliveryDraftOrderLine,
  buildDuplicatedDeliveryDraft,
  buildDefaultDeliveryDraftLabel,
  buildDeliveryBatchDraftKey,
  buildDefaultDeliveryBatchDraftLabel,
  createEmptyDeliveryBatchDraft,
  duplicateDeliveryBatchDraft,
  buildSuggestedDeliveryBatchDrafts,
  buildDeliveryDraftBatchRequestNo,
  buildSingleDeliveryRequestNo,
  buildDeliveryDraftBatchSubmission,
  buildDeliveryDraftBatchSubmissions,
  buildDeliveryOrderLineBatchSubmissionPlan,
  retainDeliveryDraftAfterOrderLineBatchSubmission,
  buildDeliveryOrderKey,
  buildDeliveryOrderSubmission,
  createDeliveryDraftKey,
  findPreferredDeliveryDraftKey,
  isPrimaryDeliveryDraftVersion,
  getNextDeliveryDraftVersion,
  getDeliveryDraftOrderLineStatus,
  retainDeliveryDraftOrderLines,
  resolvePreferredDeliveryDraftsForBatch,
  resolveDeliveryDraftOrderNos,
  summarizeDeliveryDraftPendingOrderMetrics,
  summarizeDeliveryDraftPendingOrderMeta,
  summarizeDeliveryDraftProductMeta,
  summarizeDeliveryDraftOrderNos,
  summarizeDeliveryDraftAllocationSummary,
  summarizeDeliveryDraftCoverage,
  summarizeDeliveryDraftOrderLineCoverage,
  summarizeDeliveryDraftUnreadyOrderLines,
  summarizeDeliveryDraftOrderLineBatchRatios,
  summarizeDeliveryDraftOrderLineBatchRatioHighlights,
  buildDeliveryDraftOrderLineBatchRatioItems,
  sortDeliveryDraftOrderLinesByPriority,
  groupDeliveryDraftOrderLinesByPriority,
  summarizeDeliveryDraftOrderLineGroup,
  summarizeDeliveryBatchDraft,
  summarizeDeliveryDraftProgress,
  resetDeliveryDraftActiveOrderLine,
  resolveDeliveryDraftPendingOrder,
  resolveActiveDeliveryDraftOrderLine,
  syncDeliveryDraftSnapshots,
  type DeliveryAllocationSortMode,
  type DeliveryBatchDraftSplitMode,
  buildSuggestedDeliveryAllocations,
  calculateDeliveryQuickFill,
  findDeliveryPendingOrderByKey,
  upsertDeliveryDraftOrderLine,
  type DeliveryBatchLotOption,
  type DeliveryOrderFormState,
  type DeliveryPendingOrderOption
} from "./deliveryForms";

describe("deliveryForms", () => {
  const pendingOrders: DeliveryPendingOrderOption[] = [
    {
      orderNo: "SO-001",
      itemCode: "SKU-001",
      pendingQty: "60.00"
    },
    {
      orderNo: "SO-001",
      itemCode: "SKU-002",
      pendingQty: "40.00"
    }
  ];
  const availableBatchLots: DeliveryBatchLotOption[] = [
    {
      batchNo: "BATCH-001",
      itemCode: "SKU-001",
      availableQty: "30.00"
    },
    {
      batchNo: "BATCH-002",
      itemCode: "SKU-002",
      availableQty: "25.00"
    }
  ];

  it("应按订单号和物料编码生成订单行键值", () => {
    expect(buildDeliveryOrderKey("SO-001", "SKU-001")).toBe("SO-001::SKU-001");
  });

  it("应按订单行和版本号生成发货草稿键值", () => {
    expect(createDeliveryDraftKey("SO-001::SKU-001", 2)).toBe("SO-001::SKU-001::v2");
  });

  it("应按同一订单行已有草稿数量计算下一版本号", () => {
    expect(
      getNextDeliveryDraftVersion(
        ["SO-001::SKU-001", "SO-001::SKU-002", "SO-001::SKU-001"],
        "SO-001::SKU-001"
      )
    ).toBe(3);
    expect(getNextDeliveryDraftVersion([], "SO-001::SKU-009")).toBe(1);
  });

  it("应生成带版本号的默认发货草稿标签", () => {
    expect(buildDefaultDeliveryDraftLabel("SO-001", 3)).toBe("SO-001 发货草稿 V3");
  });

  it("应识别主版本发货草稿", () => {
    expect(isPrimaryDeliveryDraftVersion(1)).toBe(true);
    expect(isPrimaryDeliveryDraftVersion(2)).toBe(false);
  });

  it("应优先返回主版本且版本号最小的草稿键值", () => {
    expect(
      findPreferredDeliveryDraftKey([
        { draftKey: "A::v2", draftVersion: 2, isPrimary: false },
        { draftKey: "A::v3", draftVersion: 3, isPrimary: true },
        { draftKey: "A::v1", draftVersion: 1, isPrimary: true }
      ])
    ).toBe("A::v1");
    expect(findPreferredDeliveryDraftKey([])).toBe("");
  });

  it("应在跨草稿批量提交时按订单行优先级只保留一份草稿", () => {
    expect(
      resolvePreferredDeliveryDraftsForBatch([
        {
          draftKey: "SO-001::SKU-001::v2",
          draftVersion: 2,
          isPrimary: false,
          orderLineKey: "SO-001::SKU-001"
        },
        {
          draftKey: "SO-001::SKU-001::v1",
          draftVersion: 1,
          isPrimary: true,
          orderLineKey: "SO-001::SKU-001"
        },
        {
          draftKey: "SO-002::SKU-003::v1",
          draftVersion: 1,
          isPrimary: true,
          orderLineKey: "SO-002::SKU-003"
        }
      ])
    ).toEqual([
      {
        draftKey: "SO-001::SKU-001::v1",
        draftVersion: 1,
        isPrimary: true,
        orderLineKey: "SO-001::SKU-001"
      },
      {
        draftKey: "SO-002::SKU-003::v1",
        draftVersion: 1,
        isPrimary: true,
        orderLineKey: "SO-002::SKU-003"
      }
    ]);
  });

  it("应在多订单行草稿与单订单行草稿同时可见时避免重复提交同一订单行", () => {
    expect(
      resolvePreferredDeliveryDraftsForBatch([
        {
          draftKey: "SO-001::SKU-001::v1",
          draftVersion: 1,
          isPrimary: true,
          orderLineKey: "SO-001::SKU-001",
          orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"]
        },
        {
          draftKey: "SO-001::SKU-002::v1",
          draftVersion: 1,
          isPrimary: true,
          orderLineKey: "SO-001::SKU-002",
          orderLineKeys: ["SO-001::SKU-002"]
        },
        {
          draftKey: "SO-002::SKU-003::v1",
          draftVersion: 1,
          isPrimary: true,
          orderLineKey: "SO-002::SKU-003",
          orderLineKeys: ["SO-002::SKU-003"]
        }
      ])
    ).toEqual([
      {
        draftKey: "SO-001::SKU-001::v1",
        draftVersion: 1,
        isPrimary: true,
        orderLineKey: "SO-001::SKU-001",
        orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"]
      },
      {
        draftKey: "SO-002::SKU-003::v1",
        draftVersion: 1,
        isPrimary: true,
        orderLineKey: "SO-002::SKU-003",
        orderLineKeys: ["SO-002::SKU-003"]
      }
    ]);
  });

  it("应基于源草稿生成新版本副本而不污染源草稿内容", () => {
    const duplicatedDraft = buildDuplicatedDeliveryDraft({
      source: {
        draftKey: "SO-001::SKU-001::v1",
        draftVersion: 1,
        isPrimary: true,
        orderNo: "SO-001",
        productName: "法兰绒",
        colorName: "灰色",
        pendingQty: "120.00",
        itemCode: "SKU-001",
        batchLotOrderFilter: "SO-001",
        deliveryNo: "DO-001",
        label: "SO-001 发货草稿 V1",
        allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }],
        submittedOrderLineCount: 0,
        orderLineKeys: ["SO-001::SKU-001"],
        activeOrderLineKey: "SO-001::SKU-001",
        orderLineDrafts: [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            activeBatchDraftKey: "SO-001::SKU-001::batch1",
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-001::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-001 发货批次 1",
                deliveryNo: "DO-001",
                allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }]
              }
            ],
            deliveryNo: "DO-001",
            allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }]
          }
        ]
      },
      nextDraftVersion: 2
    });

    expect(duplicatedDraft).toEqual({
      draftKey: "SO-001::SKU-001::v2",
      draftVersion: 2,
      isPrimary: false,
      orderNo: "SO-001",
      productName: "法兰绒",
      colorName: "灰色",
      pendingQty: "120.00",
      itemCode: "SKU-001",
      batchLotOrderFilter: "SO-001",
      deliveryNo: "DO-001",
      label: "SO-001 发货草稿 V2",
      allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }],
      submittedOrderLineCount: 0,
      orderLineKeys: ["SO-001::SKU-001"],
      activeOrderLineKey: "SO-001::SKU-001",
      orderLineDrafts: [
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-001::batch1",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-001 发货批次 1",
              deliveryNo: "DO-001",
              allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }]
            }
          ],
          deliveryNo: "DO-001",
          allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }]
        }
      ]
    });
  });

  it("应生成订单行下的发货批次草稿键值与默认标签", () => {
    expect(buildDeliveryBatchDraftKey("SO-001::SKU-001", 2)).toBe("SO-001::SKU-001::batch2");
    expect(buildDefaultDeliveryBatchDraftLabel("SO-001::SKU-001", 2)).toBe("SO-001::SKU-001 发货批次 2");
  });

  it("应创建订单行下的空白发货批次草稿", () => {
    expect(createEmptyDeliveryBatchDraft({ orderLineKey: "SO-001::SKU-001", batchDraftVersion: 1 })).toEqual({
      batchDraftKey: "SO-001::SKU-001::batch1",
      batchDraftVersion: 1,
      label: "SO-001::SKU-001 发货批次 1",
      lastSubmitStatus: null,
      lastSubmitMessage: "",
      deliveryNo: "",
      allocations: [{ batchNo: "", quantity: "" }]
    });
  });

  it("应复制当前发货批次草稿并生成新批次版本", () => {
    expect(
      duplicateDeliveryBatchDraft({
        source: {
          batchDraftKey: "SO-001::SKU-001::batch1",
          batchDraftVersion: 1,
          label: "SO-001::SKU-001 发货批次 1",
          deliveryNo: "DO-001",
          allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
        },
        orderLineKey: "SO-001::SKU-001",
        nextBatchDraftVersion: 2
      })
    ).toEqual({
      batchDraftKey: "SO-001::SKU-001::batch2",
      batchDraftVersion: 2,
      label: "SO-001::SKU-001 发货批次 2",
      lastSubmitStatus: null,
      lastSubmitMessage: "",
      deliveryNo: "DO-001",
      allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
    });
  });

  it("应按智能分配结果为订单行生成多份发货批次草稿", () => {
    expect(
      buildSuggestedDeliveryBatchDrafts({
        orderLineKey: "SO-001::SKU-001",
        pendingQty: "60.00",
        availableBatchLots: [
          {
            batchNo: "BATCH-001",
            itemCode: "SKU-001",
            availableQty: "30.00"
          },
          {
            batchNo: "BATCH-003",
            itemCode: "SKU-001",
            availableQty: "15.00"
          }
        ]
      })
    ).toEqual([
      {
        batchDraftKey: "SO-001::SKU-001::batch1",
        batchDraftVersion: 1,
        label: "SO-001::SKU-001 发货批次 1",
        lastSubmitStatus: null,
        lastSubmitMessage: "",
        deliveryNo: "",
        allocations: [{ batchNo: "BATCH-001", quantity: "30.00" }]
      },
      {
        batchDraftKey: "SO-001::SKU-001::batch2",
        batchDraftVersion: 2,
        label: "SO-001::SKU-001 发货批次 2",
        lastSubmitStatus: null,
        lastSubmitMessage: "",
        deliveryNo: "",
        allocations: [{ batchNo: "BATCH-003", quantity: "15.00" }]
      }
    ]);
  });

  it("应支持按最大批次数聚合生成发货批次草稿", () => {
    const splitMode: DeliveryBatchDraftSplitMode = "MERGE_BY_LIMIT";

    expect(
      buildSuggestedDeliveryBatchDrafts({
        orderLineKey: "SO-001::SKU-001",
        pendingQty: "60.00",
        availableBatchLots: [
          {
            batchNo: "BATCH-001",
            itemCode: "SKU-001",
            availableQty: "20.00"
          },
          {
            batchNo: "BATCH-002",
            itemCode: "SKU-001",
            availableQty: "20.00"
          },
          {
            batchNo: "BATCH-003",
            itemCode: "SKU-001",
            availableQty: "20.00"
          }
        ],
        splitMode,
        maxBatchCount: 2
      })
    ).toEqual([
      {
        batchDraftKey: "SO-001::SKU-001::batch1",
        batchDraftVersion: 1,
        label: "SO-001::SKU-001 发货批次 1",
        lastSubmitStatus: null,
        lastSubmitMessage: "",
        deliveryNo: "",
        allocations: [
          { batchNo: "BATCH-001", quantity: "20.00" },
          { batchNo: "BATCH-002", quantity: "20.00" }
        ]
      },
      {
        batchDraftKey: "SO-001::SKU-001::batch2",
        batchDraftVersion: 2,
        label: "SO-001::SKU-001 发货批次 2",
        lastSubmitStatus: null,
        lastSubmitMessage: "",
        deliveryNo: "",
        allocations: [{ batchNo: "BATCH-003", quantity: "20.00" }]
      }
    ]);
  });

  it("应支持把字符串形式的最大批次数用于聚合拆批", () => {
    expect(
      buildSuggestedDeliveryBatchDrafts({
        orderLineKey: "SO-001::SKU-001",
        pendingQty: "60.00",
        availableBatchLots: [
          {
            batchNo: "BATCH-001",
            itemCode: "SKU-001",
            availableQty: "20.00"
          },
          {
            batchNo: "BATCH-002",
            itemCode: "SKU-001",
            availableQty: "20.00"
          },
          {
            batchNo: "BATCH-003",
            itemCode: "SKU-001",
            availableQty: "20.00"
          }
        ],
        splitMode: "MERGE_BY_LIMIT",
        maxBatchCount: "2" as unknown as number
      })
    ).toHaveLength(2);
  });

  it("应支持按目标批量均分生成发货批次草稿", () => {
    const splitMode: DeliveryBatchDraftSplitMode = "BALANCE_BY_TARGET_COUNT";

    expect(
      buildSuggestedDeliveryBatchDrafts({
        orderLineKey: "SO-001::SKU-001",
        pendingQty: "60.00",
        availableBatchLots: [
          {
            batchNo: "BATCH-001",
            itemCode: "SKU-001",
            availableQty: "30.00"
          },
          {
            batchNo: "BATCH-002",
            itemCode: "SKU-001",
            availableQty: "20.00"
          },
          {
            batchNo: "BATCH-003",
            itemCode: "SKU-001",
            availableQty: "10.00"
          }
        ],
        splitMode,
        maxBatchCount: 2
      })
    ).toEqual([
      {
        batchDraftKey: "SO-001::SKU-001::batch1",
        batchDraftVersion: 1,
        label: "SO-001::SKU-001 发货批次 1",
        lastSubmitStatus: null,
        lastSubmitMessage: "",
        deliveryNo: "",
        allocations: [{ batchNo: "BATCH-001", quantity: "30.00" }]
      },
      {
        batchDraftKey: "SO-001::SKU-001::batch2",
        batchDraftVersion: 2,
        label: "SO-001::SKU-001 发货批次 2",
        lastSubmitStatus: null,
        lastSubmitMessage: "",
        deliveryNo: "",
        allocations: [
          { batchNo: "BATCH-002", quantity: "20.00" },
          { batchNo: "BATCH-003", quantity: "10.00" }
        ]
      }
    ]);
  });

  it("应支持按单批目标数量上限拆分生成发货批次草稿", () => {
    expect(
      buildSuggestedDeliveryBatchDrafts({
        orderLineKey: "SO-001::SKU-001",
        pendingQty: "25.00",
        availableBatchLots: [
          {
            batchNo: "BATCH-001",
            itemCode: "SKU-001",
            availableQty: "15.00"
          },
          {
            batchNo: "BATCH-002",
            itemCode: "SKU-001",
            availableQty: "10.00"
          }
        ],
        splitMode: "LIMIT_BY_TARGET_QTY",
        targetQtyPerBatch: 12
      })
    ).toEqual([
      {
        batchDraftKey: "SO-001::SKU-001::batch1",
        batchDraftVersion: 1,
        label: "SO-001::SKU-001 发货批次 1",
        lastSubmitStatus: null,
        lastSubmitMessage: "",
        deliveryNo: "",
        allocations: [{ batchNo: "BATCH-001", quantity: "12.00" }]
      },
      {
        batchDraftKey: "SO-001::SKU-001::batch2",
        batchDraftVersion: 2,
        label: "SO-001::SKU-001 发货批次 2",
        lastSubmitStatus: null,
        lastSubmitMessage: "",
        deliveryNo: "",
        allocations: [
          { batchNo: "BATCH-001", quantity: "3.00" },
          { batchNo: "BATCH-002", quantity: "9.00" }
        ]
      },
      {
        batchDraftKey: "SO-001::SKU-001::batch3",
        batchDraftVersion: 3,
        label: "SO-001::SKU-001 发货批次 3",
        lastSubmitStatus: null,
        lastSubmitMessage: "",
        deliveryNo: "",
        allocations: [{ batchNo: "BATCH-002", quantity: "1.00" }]
      }
    ]);
  });


  it("应为订单行补齐默认发货批次草稿结构", () => {
    const nextDraft = upsertDeliveryDraftOrderLine(
      {
        orderLineKeys: ["SO-001::SKU-001"],
        activeOrderLineKey: "SO-001::SKU-001",
        orderLineDrafts: []
      },
      {
        orderLineKey: "SO-001::SKU-001",
        deliveryNo: "",
        batchLotOrderFilter: "SO-001",
        allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
      }
    );

    expect(nextDraft.orderLineDrafts[0]).toMatchObject({
      activeBatchDraftKey: "SO-001::SKU-001::batch1",
      batchDrafts: [
        {
          batchDraftKey: "SO-001::SKU-001::batch1",
          batchDraftVersion: 1,
          label: "SO-001::SKU-001 发货批次 1",
          deliveryNo: "",
          allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
        }
      ]
    });
  });
  it("应为草稿追加或更新订单行状态", () => {
    const nextDraft = upsertDeliveryDraftOrderLine(
      {
        orderLineKeys: ["SO-001::SKU-001"],
        activeOrderLineKey: "SO-001::SKU-001",
        orderLineDrafts: [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            activeBatchDraftKey: "SO-001::SKU-001::batch1",
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-001::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-001 发货批次 1",
                deliveryNo: "",
                allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
              }
            ],
            deliveryNo: "",
            allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
          }
        ]
      },
      {
        orderLineKey: "SO-001::SKU-002",
        deliveryNo: "",
        batchLotOrderFilter: "SO-001",
        allocations: [{ batchNo: "BATCH-002", quantity: "10.00" }]
      }
    );

    expect(nextDraft.orderLineKeys).toEqual(["SO-001::SKU-001", "SO-001::SKU-002"]);
    expect(nextDraft.activeOrderLineKey).toBe("SO-001::SKU-002");
    expect(nextDraft.orderLineDrafts[1]).toMatchObject({
      orderLineKey: "SO-001::SKU-002",
      activeBatchDraftKey: "SO-001::SKU-002::batch1",
      batchDrafts: [
        {
          batchDraftKey: "SO-001::SKU-002::batch1",
          batchDraftVersion: 1,
          label: "SO-001::SKU-002 发货批次 1",
          deliveryNo: "",
          allocations: [{ batchNo: "BATCH-002", quantity: "10.00" }]
        }
      ]
    });
  });

  it("应在追加已存在订单行时仅更新该订单行而不重复新增", () => {
    const nextDraft = upsertDeliveryDraftOrderLine(
      {
        orderLineKeys: ["SO-001::SKU-001"],
        activeOrderLineKey: "SO-001::SKU-001",
        orderLineDrafts: [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            activeBatchDraftKey: "SO-001::SKU-001::batch1",
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-001::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-001 发货批次 1",
                deliveryNo: "",
                allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
              }
            ],
            deliveryNo: "",
            allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
          }
        ]
      },
      {
        orderLineKey: "SO-001::SKU-001",
        deliveryNo: "",
        batchLotOrderFilter: "SO-001",
        allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
      }
    );

    expect(nextDraft.orderLineKeys).toEqual(["SO-001::SKU-001"]);
    expect(nextDraft.orderLineDrafts[0]).toMatchObject({
      orderLineKey: "SO-001::SKU-001",
      activeBatchDraftKey: "SO-001::SKU-001::batch1",
      batchDrafts: [
        {
          batchDraftKey: "SO-001::SKU-001::batch1",
          allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
        }
      ]
    });
  });

  it("应在更新已存在订单行时保留其他批次草稿并仅覆盖当前活动批次", () => {
    const nextDraft = upsertDeliveryDraftOrderLine(
      {
        orderLineKeys: ["SO-001::SKU-001"],
        activeOrderLineKey: "SO-001::SKU-001",
        orderLineDrafts: [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            activeBatchDraftKey: "SO-001::SKU-001::batch2",
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-001::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-001 发货批次 1",
                deliveryNo: "DO-001",
                allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
              },
              {
                batchDraftKey: "SO-001::SKU-001::batch2",
                batchDraftVersion: 2,
                label: "SO-001::SKU-001 发货批次 2",
                deliveryNo: "",
                allocations: [{ batchNo: "BATCH-002", quantity: "10.00" }]
              }
            ],
            deliveryNo: "",
            allocations: [{ batchNo: "BATCH-002", quantity: "10.00" }]
          }
        ]
      },
      {
        orderLineKey: "SO-001::SKU-001",
        deliveryNo: "",
        batchLotOrderFilter: "SO-001",
        allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
      }
    );

    expect(nextDraft.orderLineDrafts[0]).toMatchObject({
      orderLineKey: "SO-001::SKU-001",
      activeBatchDraftKey: "SO-001::SKU-001::batch2",
      batchDrafts: [
        {
          batchDraftKey: "SO-001::SKU-001::batch1",
          allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
        },
        {
          batchDraftKey: "SO-001::SKU-001::batch2",
          allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
        }
      ]
    });
  });

  it("应解析草稿当前活动订单行状态", () => {
    expect(
      resolveActiveDeliveryDraftOrderLine({
        orderLineKeys: ["SO-001::SKU-001"],
        activeOrderLineKey: "SO-001::SKU-001",
        orderLineDrafts: [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            activeBatchDraftKey: "SO-001::SKU-001::batch1",
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-001::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-001 发货批次 1",
                deliveryNo: "",
                allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
              }
            ],
            deliveryNo: "",
            allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
          }
        ]
      })
    ).toMatchObject({
      orderLineKey: "SO-001::SKU-001",
      activeBatchDraftKey: "SO-001::SKU-001::batch1",
      allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
    });
  });

  it("应在活动订单行缺失时回退到首条订单行状态", () => {
    expect(
      resolveActiveDeliveryDraftOrderLine({
        orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
        activeOrderLineKey: "SO-001::SKU-404",
        orderLineDrafts: [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            activeBatchDraftKey: "SO-001::SKU-001::batch1",
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-001::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-001 发货批次 1",
                deliveryNo: "",
                allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
              }
            ],
            deliveryNo: "",
            allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
          },
          {
            orderLineKey: "SO-001::SKU-002",
            batchLotOrderFilter: "SO-001",
            activeBatchDraftKey: "SO-001::SKU-002::batch1",
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-002::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-002 发货批次 1",
                deliveryNo: "",
                allocations: [{ batchNo: "BATCH-002", quantity: "10.00" }]
              }
            ],
            deliveryNo: "",
            allocations: [{ batchNo: "BATCH-002", quantity: "10.00" }]
          }
        ]
      })
    ).toMatchObject({
      orderLineKey: "SO-001::SKU-001",
      activeBatchDraftKey: "SO-001::SKU-001::batch1",
      allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
    });
  });

  it("应在草稿提交后移除当前订单行并切到剩余首条订单行", () => {
    expect(
      completeDeliveryDraftOrderLine({
        draftKey: "SO-001::SKU-001::v1",
        draftVersion: 1,
        isPrimary: true,
        orderNo: "SO-001",
        productName: "法兰绒",
        colorName: "灰色",
        pendingQty: "120.00",
        itemCode: "SKU-001",
        batchLotOrderFilter: "SO-001",
        deliveryNo: "DO-001",
        label: "SO-001 发货草稿 V1",
        allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }],
        submittedOrderLineCount: 0,
        orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
        activeOrderLineKey: "SO-001::SKU-001",
        orderLineDrafts: [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            activeBatchDraftKey: "SO-001::SKU-001::batch1",
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-001::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-001 发货批次 1",
                deliveryNo: "DO-001",
                allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }]
              }
            ],
            deliveryNo: "DO-001",
            allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }]
          },
          {
            orderLineKey: "SO-001::SKU-002",
            batchLotOrderFilter: "SO-001",
            activeBatchDraftKey: "SO-001::SKU-002::batch1",
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-002::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-002 发货批次 1",
                deliveryNo: "",
                allocations: [{ batchNo: "BATCH-002", quantity: "18.00" }]
              }
            ],
            deliveryNo: "",
            allocations: [{ batchNo: "BATCH-002", quantity: "18.00" }]
          }
        ]
      })
    ).toEqual({
      draftKey: "SO-001::SKU-001::v1",
      draftVersion: 1,
      isPrimary: true,
      orderNo: "SO-001",
      productName: "法兰绒",
      colorName: "灰色",
      pendingQty: "120.00",
      itemCode: "SKU-001",
      batchLotOrderFilter: "SO-001",
      deliveryNo: "",
      label: "SO-001 发货草稿 V1",
      allocations: [{ batchNo: "BATCH-002", quantity: "18.00" }],
      submittedOrderLineCount: 1,
      orderLineKeys: ["SO-001::SKU-002"],
      activeOrderLineKey: "SO-001::SKU-002",
      orderLineDrafts: [
        {
          orderLineKey: "SO-001::SKU-002",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-002::batch1",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-002::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-002 发货批次 1",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-002", quantity: "18.00" }]
            }
          ],
          deliveryNo: "",
          allocations: [{ batchNo: "BATCH-002", quantity: "18.00" }]
        }
      ]
    });
  });

  it("应在草稿提交后最后一条订单行完成时返回空草稿", () => {
    expect(
      completeDeliveryDraftOrderLine({
        draftKey: "SO-001::SKU-001::v1",
        draftVersion: 1,
        isPrimary: true,
        orderNo: "SO-001",
        productName: "法兰绒",
        colorName: "灰色",
        pendingQty: "120.00",
        itemCode: "SKU-001",
        batchLotOrderFilter: "SO-001",
        deliveryNo: "DO-001",
        label: "SO-001 发货草稿 V1",
        allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }],
        submittedOrderLineCount: 0,
        orderLineKeys: ["SO-001::SKU-001"],
        activeOrderLineKey: "SO-001::SKU-001",
        orderLineDrafts: [
          {
            orderLineKey: "SO-001::SKU-001",
            deliveryNo: "DO-001",
            batchLotOrderFilter: "SO-001",
            allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }]
          }
        ]
      })
    ).toBeNull();
  });

  it("应仅重置草稿当前活动订单行的分配内容", () => {
    expect(
      resetDeliveryDraftActiveOrderLine({
        draftKey: "SO-001::SKU-001::v1",
        draftVersion: 1,
        isPrimary: true,
        orderNo: "SO-001",
        productName: "法兰绒",
        colorName: "灰色",
        pendingQty: "120.00",
        itemCode: "SKU-001",
        batchLotOrderFilter: "SO-001",
        deliveryNo: "DO-001",
        label: "SO-001 发货草稿 V1",
        allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }],
        submittedOrderLineCount: 0,
        orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
        activeOrderLineKey: "SO-001::SKU-002",
        orderLineDrafts: [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            activeBatchDraftKey: "SO-001::SKU-001::batch1",
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-001::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-001 发货批次 1",
                deliveryNo: "DO-001",
                allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }]
              }
            ],
            deliveryNo: "DO-001",
            allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }]
          },
          {
            orderLineKey: "SO-001::SKU-002",
            batchLotOrderFilter: "SO-001",
            activeBatchDraftKey: "SO-001::SKU-002::batch1",
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-002::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-002 发货批次 1",
                deliveryNo: "DO-002",
                allocations: [{ batchNo: "BATCH-002", quantity: "18.00" }]
              }
            ],
            deliveryNo: "DO-002",
            allocations: [{ batchNo: "BATCH-002", quantity: "18.00" }]
          }
        ]
      })
    ).toEqual({
      draftKey: "SO-001::SKU-001::v1",
      draftVersion: 1,
      isPrimary: true,
      orderNo: "SO-001",
      productName: "法兰绒",
      colorName: "灰色",
      pendingQty: "120.00",
      itemCode: "SKU-001",
      batchLotOrderFilter: "SO-001",
      deliveryNo: "",
      label: "SO-001 发货草稿 V1",
      allocations: [{ batchNo: "", quantity: "" }],
      submittedOrderLineCount: 0,
      orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
      activeOrderLineKey: "SO-001::SKU-002",
      orderLineDrafts: [
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-001::batch1",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-001 发货批次 1",
              deliveryNo: "DO-001",
              allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }]
            }
          ],
          deliveryNo: "DO-001",
          allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }]
        },
        {
          orderLineKey: "SO-001::SKU-002",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-002::batch1",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-002::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-002 发货批次 1",
              deliveryNo: "",
              allocations: [{ batchNo: "", quantity: "" }]
            }
          ],
          deliveryNo: "",
          allocations: [{ batchNo: "", quantity: "" }]
        }
      ]
    });
  });

  it("应按当前活动订单行解析草稿头部展示用的待发订单", () => {
    expect(
      resolveDeliveryDraftPendingOrder(
        {
          draftKey: "SO-001::SKU-001::v1",
          draftVersion: 1,
          isPrimary: true,
          orderNo: "SO-001",
          productName: "法兰绒",
          colorName: "灰色",
          pendingQty: "120.00",
          itemCode: "SKU-001",
          batchLotOrderFilter: "SO-001",
          deliveryNo: "",
          label: "SO-001 发货草稿 V1",
          allocations: [{ batchNo: "", quantity: "" }],
          submittedOrderLineCount: 0,
          orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
          activeOrderLineKey: "SO-001::SKU-002",
          orderLineDrafts: [
            {
              orderLineKey: "SO-001::SKU-001",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "", quantity: "" }]
            },
            {
              orderLineKey: "SO-001::SKU-002",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "", quantity: "" }]
            }
          ]
        },
        [
          {
            orderNo: "SO-001",
            itemCode: "SKU-001",
            productName: "法兰绒",
            colorName: "灰色",
            pendingQty: "60.00"
          },
          {
            orderNo: "SO-001",
            itemCode: "SKU-002",
            productName: "摇粒绒",
            colorName: "蓝色",
            pendingQty: "40.00"
          }
        ]
      )
    ).toEqual({
      orderNo: "SO-001",
      itemCode: "SKU-002",
      productName: "摇粒绒",
      colorName: "蓝色",
      pendingQty: "40.00"
    });
  });

  it("应按最新待发订单同步草稿快照字段", () => {
    expect(
      syncDeliveryDraftSnapshots(
        [
          {
            draftKey: "SO-001::SKU-001::v1",
            draftVersion: 1,
            isPrimary: true,
            orderNo: "SO-001",
            customerName: "旧客户",
            productName: "旧法兰绒",
            colorName: "旧灰色",
            pendingQty: "120.00",
            orderQty: "200.00",
            shippedQty: "80.00",
            deliveryDueDate: "2026-06-18",
            remark: "旧备注",
            status: "OLD_STATUS",
            itemCode: "SKU-001",
            batchLotOrderFilter: "SO-001",
            deliveryNo: "",
            label: "SO-001 发货草稿 V1",
            allocations: [{ batchNo: "", quantity: "" }],
            submittedOrderLineCount: 0,
            orderLineKeys: ["SO-001::SKU-001"],
            activeOrderLineKey: "SO-001::SKU-001",
            orderLineDrafts: [
              {
                orderLineKey: "SO-001::SKU-001",
                batchLotOrderFilter: "SO-001",
                allocations: [{ batchNo: "", quantity: "" }]
              }
            ]
          }
        ],
        [
          {
            orderNo: "SO-001",
            customerName: "新客户",
            itemCode: "SKU-001",
            productName: "新法兰绒",
            colorName: "新灰色",
            pendingQty: "66.00",
            orderQty: "210.00",
            shippedQty: "144.00",
            deliveryDueDate: "2026-06-25",
            remark: "更新备注",
            status: "READY_TO_DELIVER"
          }
        ]
      )
    ).toEqual([
      {
        draftKey: "SO-001::SKU-001::v1",
        draftVersion: 1,
        isPrimary: true,
        orderNo: "SO-001",
        customerName: "新客户",
        productName: "新法兰绒",
        colorName: "新灰色",
        pendingQty: "66.00",
        orderQty: "210.00",
        shippedQty: "144.00",
        deliveryDueDate: "2026-06-25",
        remark: "更新备注",
        status: "READY_TO_DELIVER",
        itemCode: "SKU-001",
        batchLotOrderFilter: "SO-001",
        deliveryNo: "",
        label: "SO-001 发货草稿 V1",
        allocations: [{ batchNo: "", quantity: "" }],
        submittedOrderLineCount: 0,
        orderLineKeys: ["SO-001::SKU-001"],
        activeOrderLineKey: "SO-001::SKU-001",
        orderLineDrafts: [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            allocations: [{ batchNo: "", quantity: "" }]
          }
        ]
      }
    ]);
  });

  it("应识别草稿订单行的未开始分配中已完成状态", () => {
    expect(
      getDeliveryDraftOrderLineStatus({
        allocations: [{ batchNo: "", quantity: "" }]
      })
    ).toBe("NOT_STARTED");
    expect(
      getDeliveryDraftOrderLineStatus({
        allocations: [{ batchNo: "BATCH-001", quantity: "" }]
      })
    ).toBe("IN_PROGRESS");
    expect(
      getDeliveryDraftOrderLineStatus({
        allocations: [{ batchNo: "BATCH-001", quantity: "12.00" }]
      })
    ).toBe("COMPLETED");
  });

  it("应在草稿提交推进后累计已提交订单行数量", () => {
    expect(
      completeDeliveryDraftOrderLine({
        draftKey: "SO-001::SKU-001::v1",
        draftVersion: 1,
        isPrimary: true,
        orderNo: "SO-001",
        productName: "法兰绒",
        colorName: "灰色",
        pendingQty: "120.00",
        itemCode: "SKU-001",
        batchLotOrderFilter: "SO-001",
        deliveryNo: "DO-001",
        label: "SO-001 发货草稿 V1",
        allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }],
        submittedOrderLineCount: 0,
        orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
        activeOrderLineKey: "SO-001::SKU-001",
        orderLineDrafts: [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            allocations: [{ batchNo: "BATCH-001", quantity: "40.00" }]
          },
          {
            orderLineKey: "SO-001::SKU-002",
            batchLotOrderFilter: "SO-001",
            allocations: [{ batchNo: "BATCH-002", quantity: "18.00" }]
          }
        ]
      })?.submittedOrderLineCount
    ).toBe(1);
  });

  it("应按批次分配明细统计已分配待发剩余和是否可提交", () => {
    expect(
      summarizeDeliveryBatchDraft({
        pendingQty: "40.00",
        allocations: [
          { batchNo: "BATCH-001", quantity: "12.00" },
          { batchNo: "BATCH-002", quantity: "8.00" }
        ]
      })
    ).toEqual({
      allocatedQty: "20.00",
      remainingQty: "20.00",
      isReady: true
    });
  });

  it("应在批次未填写有效数量时标记为不可提交", () => {
    expect(
      summarizeDeliveryBatchDraft({
        pendingQty: "40.00",
        allocations: [{ batchNo: "", quantity: "" }]
      })
    ).toEqual({
      allocatedQty: "0.00",
      remainingQty: "40.00",
      isReady: false
    });
  });

  it("应按已提交数统计草稿待处理数量", () => {
    expect(
      summarizeDeliveryDraftProgress({
        submittedOrderLineCount: 1,
        orderLineDrafts: [
          { allocations: [{ batchNo: "", quantity: "" }] },
          { allocations: [{ batchNo: "BATCH-001", quantity: "12.00" }] },
          { allocations: [{ batchNo: "BATCH-002", quantity: "" }] }
        ]
      })
    ).toEqual({
      totalOrderLines: 3,
      submittedOrderLines: 1,
      pendingOrderLines: 3,
      notStartedOrderLines: 1,
      inProgressOrderLines: 1,
      completedOrderLines: 1
    });
  });

  it("应按选中的订单行提交带 itemCode 的发货载荷", () => {
    const form: DeliveryOrderFormState = {
      deliveryNo: "DO-001",
      orderLineKey: "SO-001::SKU-002",
      allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
    };

    expect(buildDeliveryOrderSubmission(form, pendingOrders, availableBatchLots)).toEqual({
      requestNo: buildSingleDeliveryRequestNo({
        orderLineKey: "SO-001::SKU-002",
        deliveryNo: "DO-001",
        allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
      }),
      deliveryNo: "DO-001",
      orderNo: "SO-001",
      itemCode: "SKU-002",
      allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
    });
  });

  it("应为相同单笔发货内容生成稳定请求号", () => {
    const first = buildSingleDeliveryRequestNo({
      orderLineKey: "SO-001::SKU-002",
      deliveryNo: "DO-001",
      allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
    });
    const second = buildSingleDeliveryRequestNo({
      orderLineKey: "SO-001::SKU-002",
      deliveryNo: "DO-001",
      allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
    });

    expect(first).toBe(second);
    expect(first).toMatch(/^REQ-SINGLE-/);
  });

  it("应在单笔发货内容变更时生成不同请求号", () => {
    expect(
      buildSingleDeliveryRequestNo({
        orderLineKey: "SO-001::SKU-002",
        deliveryNo: "DO-001",
        allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
      })
    ).not.toBe(
      buildSingleDeliveryRequestNo({
        orderLineKey: "SO-001::SKU-002",
        deliveryNo: "DO-001",
        allocations: [{ batchNo: "BATCH-002", quantity: "20" }]
      })
    );
  });

  it("应在发货单号留空时构建允许后端自动生成的单笔发货载荷", () => {
    const form: DeliveryOrderFormState = {
      deliveryNo: "   ",
      orderLineKey: "SO-001::SKU-002",
      allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
    };

    expect(buildDeliveryOrderSubmission(form, pendingOrders, availableBatchLots)).toEqual({
      requestNo: buildSingleDeliveryRequestNo({
        orderLineKey: "SO-001::SKU-002",
        allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
      }),
      orderNo: "SO-001",
      itemCode: "SKU-002",
      allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
    });
  });


  it("应为相同批量发货内容生成稳定请求号", () => {
    const first = buildDeliveryDraftBatchRequestNo({
      orderNo: "SO-001",
      lines: [
        {
          itemCode: "SKU-001",
          deliveryNo: "DO-001",
          allocations: [{ batchNo: "BATCH-001", quantity: "20" }]
        },
        {
          itemCode: "SKU-002",
          deliveryNo: "",
          allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
        }
      ]
    });
    const second = buildDeliveryDraftBatchRequestNo({
      orderNo: "SO-001",
      lines: [
        {
          itemCode: "SKU-001",
          deliveryNo: "DO-001",
          allocations: [{ batchNo: "BATCH-001", quantity: "20" }]
        },
        {
          itemCode: "SKU-002",
          deliveryNo: "",
          allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
        }
      ]
    });

    expect(first).toBe(second);
    expect(first).toMatch(/^REQ-BATCH-/);
  });

  it("应在批量发货内容变更时生成不同请求号", () => {
    expect(
      buildDeliveryDraftBatchRequestNo({
        orderNo: "SO-001",
        lines: [
          {
            itemCode: "SKU-001",
            deliveryNo: "DO-001",
            allocations: [{ batchNo: "BATCH-001", quantity: "20" }]
          }
        ]
      })
    ).not.toBe(
      buildDeliveryDraftBatchRequestNo({
        orderNo: "SO-001",
        lines: [
          {
            itemCode: "SKU-001",
            deliveryNo: "DO-001",
            allocations: [{ batchNo: "BATCH-001", quantity: "18" }]
          }
        ]
      })
    );
  });

  it("应把同一草稿中的多条订单行构建成批量发货载荷", () => {
    expect(
      buildDeliveryDraftBatchSubmission(
        {
          orderNo: "SO-001",
          orderLineDrafts: [
            {
              orderLineKey: "SO-001::SKU-001",
              deliveryNo: "DO-001",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "BATCH-001", quantity: "20" }]
            },
            {
              orderLineKey: "SO-001::SKU-002",
              deliveryNo: "",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
            }
          ]
        },
        pendingOrders,
        availableBatchLots
      )
    ).toEqual({
      requestNo: buildDeliveryDraftBatchRequestNo({
        orderNo: "SO-001",
        lines: [
          {
            deliveryNo: "DO-001",
            itemCode: "SKU-001",
            allocations: [{ batchNo: "BATCH-001", quantity: "20" }]
          },
          {
            itemCode: "SKU-002",
            allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
          }
        ]
      }),
      orderNo: "SO-001",
      lines: [
        {
          deliveryNo: "DO-001",
          itemCode: "SKU-001",
          allocations: [{ batchNo: "BATCH-001", quantity: "20" }]
        },
        {
          itemCode: "SKU-002",
          allocations: [{ batchNo: "BATCH-002", quantity: "25" }]
        }
      ]
    });
  });

  it("应在草稿仍有未完成订单行时拒绝批量发货载荷构建", () => {
    expect(() =>
      buildDeliveryDraftBatchSubmission(
        {
          orderNo: "SO-001",
          orderLineDrafts: [
            {
              orderLineKey: "SO-001::SKU-001",
              deliveryNo: "DO-001",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "BATCH-001", quantity: "20" }]
            },
            {
              orderLineKey: "SO-001::SKU-002",
              deliveryNo: "",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "BATCH-002", quantity: "" }]
            }
          ]
        },
        pendingOrders,
        availableBatchLots
      )
    ).toThrowError("当前草稿仍有订单行未完成分配");
  });

  it("应解析跨订单草稿关联到的全部订单号", () => {
    expect(
      resolveDeliveryDraftOrderNos({
        orderNo: "SO-001",
        orderLineKeys: ["SO-001::SKU-001", "SO-002::SKU-003", "SO-001::SKU-002"]
      })
    ).toEqual(["SO-001", "SO-002"]);
  });

  it("应为跨订单草稿生成混合订单摘要文案", () => {
    expect(
      summarizeDeliveryDraftOrderNos({
        orderNo: "SO-001",
        orderLineKeys: ["SO-001::SKU-001", "SO-002::SKU-003", "SO-003::SKU-005"]
      })
    ).toBe("SO-001 等 3 个订单");
  });

  it("应汇总跨订单草稿的客户和数量摘要", () => {
    expect(
      summarizeDeliveryDraftPendingOrderMetrics(
        {
          orderNo: "SO-001",
          orderLineKeys: ["SO-001::SKU-001", "SO-002::SKU-003"]
        },
        [
          {
            orderNo: "SO-001",
            itemCode: "SKU-001",
            pendingQty: "40.00",
            customerName: "客户甲",
            orderQty: "100.00",
            shippedQty: "60.00"
          },
          {
            orderNo: "SO-002",
            itemCode: "SKU-003",
            pendingQty: "30.00",
            customerName: "客户乙",
            orderQty: "80.00",
            shippedQty: "50.00"
          }
        ]
      )
    ).toEqual({
      customerSummary: "客户甲 等 2 个客户",
      orderQty: "180.00",
      shippedQty: "110.00",
      pendingQty: "70.00"
    });
  });

  it("应在跨订单草稿全部不在待发列表时返回空摘要以便界面走草稿兜底", () => {
    expect(
      summarizeDeliveryDraftPendingOrderMetrics(
        {
          orderNo: "SO-001",
          orderLineKeys: ["SO-009::SKU-999"]
        },
        pendingOrders
      )
    ).toEqual({
      customerSummary: "",
      orderQty: "",
      shippedQty: "",
      pendingQty: ""
    });
  });

  it("应在跨订单草稿全部不在待发列表时返回空元信息以便界面走草稿兜底", () => {
    expect(
      summarizeDeliveryDraftPendingOrderMeta(
        {
          orderNo: "SO-001",
          orderLineKeys: ["SO-009::SKU-999"]
        },
        pendingOrders
      )
    ).toEqual({
      deliveryDueDate: null,
      status: "",
      remark: ""
    });
  });

  it("应汇总跨订单草稿的交期状态和备注摘要", () => {
    expect(
      summarizeDeliveryDraftPendingOrderMeta(
        {
          orderNo: "SO-001",
          orderLineKeys: ["SO-001::SKU-001", "SO-002::SKU-003"]
        },
        [
          {
            orderNo: "SO-001",
            itemCode: "SKU-001",
            pendingQty: "40.00",
            deliveryDueDate: "2026-06-30",
            status: "PENDING",
            remark: "加急"
          },
          {
            orderNo: "SO-002",
            itemCode: "SKU-003",
            pendingQty: "30.00",
            deliveryDueDate: "2026-06-28",
            status: "CONFIRMED",
            remark: "常规"
          }
        ]
      )
    ).toEqual({
      deliveryDueDate: "2026-06-28",
      status: "多订单混合",
      remark: "多订单汇总"
    });
  });

  it("应汇总跨订单草稿的物料和颜色摘要", () => {
    expect(
      summarizeDeliveryDraftProductMeta(
        {
          orderNo: "SO-001",
          orderLineKeys: ["SO-001::SKU-001", "SO-002::SKU-003"]
        },
        [
          {
            orderNo: "SO-001",
            itemCode: "SKU-001",
            pendingQty: "40.00",
            productName: "法兰绒",
            colorName: "灰色"
          },
          {
            orderNo: "SO-002",
            itemCode: "SKU-003",
            pendingQty: "30.00",
            productName: "牛奶绒",
            colorName: "蓝色"
          }
        ]
      )
    ).toEqual({
      productSummary: "多款混合",
      colorSummary: "多颜色混合"
    });
  });

  it("应汇总草稿级总待发总可发与总批次数摘要", () => {
    expect(
      summarizeDeliveryDraftAllocationSummary(
        {
          orderNo: "SO-001",
          orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
          orderLineDrafts: [
            {
              orderLineKey: "SO-001::SKU-001",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "", quantity: "" }],
              batchDrafts: [
                {
                  batchDraftKey: "SO-001::SKU-001::batch1",
                  batchDraftVersion: 1,
                  label: "SO-001::SKU-001 发货批次 1",
                  allocations: [{ batchNo: "", quantity: "" }]
                }
              ]
            },
            {
              orderLineKey: "SO-001::SKU-002",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "", quantity: "" }],
              batchDrafts: [
                {
                  batchDraftKey: "SO-001::SKU-002::batch1",
                  batchDraftVersion: 1,
                  label: "SO-001::SKU-002 发货批次 1",
                  allocations: [{ batchNo: "", quantity: "" }]
                },
                {
                  batchDraftKey: "SO-001::SKU-002::batch2",
                  batchDraftVersion: 2,
                  label: "SO-001::SKU-002 发货批次 2",
                  allocations: [{ batchNo: "", quantity: "" }]
                }
              ]
            }
          ]
        },
        [
          {
            orderNo: "SO-001",
            itemCode: "SKU-001",
            pendingQty: "20.00"
          },
          {
            orderNo: "SO-001",
            itemCode: "SKU-002",
            pendingQty: "10.00"
          }
        ],
        [
          {
            batchNo: "REC-LOT-02",
            itemCode: "SKU-001",
            availableQty: "20.00"
          },
          {
            batchNo: "REC-LOT-03",
            itemCode: "SKU-002",
            availableQty: "10.00"
          },
          {
            batchNo: "REC-LOT-04",
            itemCode: "SKU-999",
            availableQty: "99.00"
          }
        ]
      )
    ).toEqual({
      totalPendingQty: "30.00",
      totalAvailableQty: "30.00",
      totalBatchDraftCount: "3"
    });
  });

  it("应识别草稿级可发不足预警", () => {
    expect(
      summarizeDeliveryDraftCoverage(
        {
          orderNo: "SO-001",
          orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
          orderLineDrafts: [
            {
              orderLineKey: "SO-001::SKU-001",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "REC-LOT-01", quantity: "20.00" }],
              batchDrafts: [
                {
                  batchDraftKey: "SO-001::SKU-001::batch1",
                  batchDraftVersion: 1,
                  label: "SO-001::SKU-001 发货批次 1",
                  allocations: [{ batchNo: "REC-LOT-01", quantity: "20.00" }]
                }
              ]
            },
            {
              orderLineKey: "SO-001::SKU-002",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "REC-LOT-02", quantity: "4.00" }],
              batchDrafts: [
                {
                  batchDraftKey: "SO-001::SKU-002::batch1",
                  batchDraftVersion: 1,
                  label: "SO-001::SKU-002 发货批次 1",
                  allocations: [{ batchNo: "REC-LOT-02", quantity: "4.00" }]
                }
              ]
            }
          ]
        },
        [
          {
            orderNo: "SO-001",
            itemCode: "SKU-001",
            pendingQty: "20.00"
          },
          {
            orderNo: "SO-001",
            itemCode: "SKU-002",
            pendingQty: "10.00"
          }
        ]
      )
    ).toEqual({
      uncoveredOrderLineCount: "1",
      insufficientOrderLineCount: "1",
      totalAllocatedQty: "24.00",
      totalUncoveredQty: "6.00"
    });
  });

  it("应在草稿全部覆盖时返回零预警摘要", () => {
    expect(
      summarizeDeliveryDraftCoverage(
        {
          orderNo: "SO-001",
          orderLineKeys: ["SO-001::SKU-001"],
          orderLineDrafts: [
            {
              orderLineKey: "SO-001::SKU-001",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "REC-LOT-01", quantity: "20.00" }],
              batchDrafts: [
                {
                  batchDraftKey: "SO-001::SKU-001::batch1",
                  batchDraftVersion: 1,
                  label: "SO-001::SKU-001 发货批次 1",
                  allocations: [{ batchNo: "REC-LOT-01", quantity: "20.00" }]
                }
              ]
            }
          ]
        },
        [
          {
            orderNo: "SO-001",
            itemCode: "SKU-001",
            pendingQty: "20.00"
          }
        ]
      )
    ).toEqual({
      uncoveredOrderLineCount: "0",
      insufficientOrderLineCount: "0",
      totalAllocatedQty: "20.00",
      totalUncoveredQty: "0.00"
    });
  });

  it("应汇总订单行级累计分配覆盖率有效批次与缺口摘要", () => {
    expect(
      summarizeDeliveryDraftOrderLineCoverage(
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          allocations: [{ batchNo: "REC-LOT-01", quantity: "12.00" }],
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-001 发货批次 1",
              allocations: [{ batchNo: "REC-LOT-01", quantity: "12.00" }]
            },
            {
              batchDraftKey: "SO-001::SKU-001::batch2",
              batchDraftVersion: 2,
              label: "SO-001::SKU-001 发货批次 2",
              allocations: [{ batchNo: "REC-LOT-02", quantity: "3.00" }]
            },
            {
              batchDraftKey: "SO-001::SKU-001::batch3",
              batchDraftVersion: 3,
              label: "SO-001::SKU-001 发货批次 3",
              allocations: [{ batchNo: "", quantity: "" }]
            }
          ]
        },
        {
          orderNo: "SO-001",
          itemCode: "SKU-001",
          pendingQty: "20.00"
        }
      )
    ).toEqual({
      allocatedQty: "15.00",
      uncoveredQty: "5.00",
      readyBatchCount: "2",
      totalBatchCount: "3",
      coverageRate: "75%"
    });
  });

  it("应在订单行没有有效批次时返回零覆盖摘要", () => {
    expect(
      summarizeDeliveryDraftOrderLineCoverage(
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          allocations: [{ batchNo: "", quantity: "" }],
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-001 发货批次 1",
              allocations: [{ batchNo: "", quantity: "" }]
            }
          ]
        },
        {
          orderNo: "SO-001",
          itemCode: "SKU-001",
          pendingQty: "20.00"
        }
      )
    ).toEqual({
      allocatedQty: "0.00",
      uncoveredQty: "20.00",
      readyBatchCount: "0",
      totalBatchCount: "1",
      coverageRate: "0%"
    });
  });

  it("应汇总草稿中未形成可提交批次的订单行摘要", () => {
    expect(
      summarizeDeliveryDraftUnreadyOrderLines(
        {
          orderNo: "SO-001",
          orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
          orderLineDrafts: [
            {
              orderLineKey: "SO-001::SKU-001",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "", quantity: "" }],
              batchDrafts: [
                {
                  batchDraftKey: "SO-001::SKU-001::batch1",
                  batchDraftVersion: 1,
                  label: "SO-001::SKU-001 发货批次 1",
                  allocations: [{ batchNo: "", quantity: "" }]
                }
              ]
            },
            {
              orderLineKey: "SO-001::SKU-002",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "REC-LOT-02", quantity: "8.00" }],
              batchDrafts: [
                {
                  batchDraftKey: "SO-001::SKU-002::batch1",
                  batchDraftVersion: 1,
                  label: "SO-001::SKU-002 发货批次 1",
                  allocations: [{ batchNo: "REC-LOT-02", quantity: "8.00" }]
                }
              ]
            }
          ]
        },
        [
          {
            orderNo: "SO-001",
            itemCode: "SKU-001",
            pendingQty: "20.00"
          },
          {
            orderNo: "SO-001",
            itemCode: "SKU-002",
            pendingQty: "8.00"
          }
        ]
      )
    ).toEqual({
      count: "1",
      labels: ["SO-001::SKU-001"]
    });
  });

  it("应汇总订单行各批次占当前待发数量的拆分占比", () => {
    expect(
      summarizeDeliveryDraftOrderLineBatchRatios(
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          allocations: [{ batchNo: "REC-LOT-01", quantity: "12.00" }],
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-001 发货批次 1",
              allocations: [{ batchNo: "REC-LOT-01", quantity: "12.00" }]
            },
            {
              batchDraftKey: "SO-001::SKU-001::batch2",
              batchDraftVersion: 2,
              label: "SO-001::SKU-001 发货批次 2",
              allocations: [{ batchNo: "REC-LOT-02", quantity: "3.00" }]
            },
            {
              batchDraftKey: "SO-001::SKU-001::batch3",
              batchDraftVersion: 3,
              label: "SO-001::SKU-001 发货批次 3",
              allocations: [{ batchNo: "", quantity: "" }]
            }
          ]
        },
        {
          orderNo: "SO-001",
          itemCode: "SKU-001",
          pendingQty: "20.00"
        }
      )
    ).toEqual([
      "SO-001::SKU-001 发货批次 1 60%",
      "SO-001::SKU-001 发货批次 2 15%",
      "SO-001::SKU-001 发货批次 3 0%"
    ]);
  });

  it("应汇总订单行主批次占比与零占比批次数量", () => {
    expect(
      summarizeDeliveryDraftOrderLineBatchRatioHighlights(
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          allocations: [{ batchNo: "REC-LOT-01", quantity: "12.00" }],
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-001 发货批次 1",
              allocations: [{ batchNo: "REC-LOT-01", quantity: "12.00" }]
            },
            {
              batchDraftKey: "SO-001::SKU-001::batch2",
              batchDraftVersion: 2,
              label: "SO-001::SKU-001 发货批次 2",
              allocations: [{ batchNo: "REC-LOT-02", quantity: "3.00" }]
            },
            {
              batchDraftKey: "SO-001::SKU-001::batch3",
              batchDraftVersion: 3,
              label: "SO-001::SKU-001 发货批次 3",
              allocations: [{ batchNo: "", quantity: "" }]
            }
          ]
        },
        {
          orderNo: "SO-001",
          itemCode: "SKU-001",
          pendingQty: "20.00"
        }
      )
    ).toEqual({
      dominantBatchLabel: "SO-001::SKU-001 发货批次 1",
      dominantBatchRatio: "60%",
      zeroRatioBatchCount: "1"
    });
  });

  it("应按占比降序返回订单行批次占比结构化列表并标记主批次与零占比", () => {
    expect(
      buildDeliveryDraftOrderLineBatchRatioItems(
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          allocations: [{ batchNo: "REC-LOT-01", quantity: "12.00" }],
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch2",
              batchDraftVersion: 2,
              label: "SO-001::SKU-001 发货批次 2",
              allocations: [{ batchNo: "REC-LOT-02", quantity: "3.00" }]
            },
            {
              batchDraftKey: "SO-001::SKU-001::batch3",
              batchDraftVersion: 3,
              label: "SO-001::SKU-001 发货批次 3",
              allocations: [{ batchNo: "", quantity: "" }]
            },
            {
              batchDraftKey: "SO-001::SKU-001::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-001 发货批次 1",
              allocations: [{ batchNo: "REC-LOT-01", quantity: "12.00" }]
            }
          ]
        },
        {
          orderNo: "SO-001",
          itemCode: "SKU-001",
          pendingQty: "20.00"
        }
      )
    ).toEqual([
      {
        label: "SO-001::SKU-001 发货批次 1",
        ratio: "60%",
        isDominant: true,
        isZeroRatio: false
      },
      {
        label: "SO-001::SKU-001 发货批次 2",
        ratio: "15%",
        isDominant: false,
        isZeroRatio: false
      },
      {
        label: "SO-001::SKU-001 发货批次 3",
        ratio: "0%",
        isDominant: false,
        isZeroRatio: true
      }
    ]);
  });

  it("应按未就绪优先覆盖不足次之的顺序排序草稿订单行", () => {
    expect(
      sortDeliveryDraftOrderLinesByPriority(
        [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            allocations: [{ batchNo: "", quantity: "" }],
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-001::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-001 发货批次 1",
                allocations: [{ batchNo: "", quantity: "" }]
              }
            ]
          },
          {
            orderLineKey: "SO-001::SKU-002",
            batchLotOrderFilter: "SO-001",
            allocations: [{ batchNo: "REC-LOT-02", quantity: "8.00" }],
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-002::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-002 发货批次 1",
                allocations: [{ batchNo: "REC-LOT-02", quantity: "8.00" }]
              }
            ]
          },
          {
            orderLineKey: "SO-001::SKU-003",
            batchLotOrderFilter: "SO-001",
            allocations: [{ batchNo: "REC-LOT-03", quantity: "10.00" }],
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-003::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-003 发货批次 1",
                allocations: [{ batchNo: "REC-LOT-03", quantity: "10.00" }]
              }
            ]
          }
        ],
        [
          { orderNo: "SO-001", itemCode: "SKU-001", pendingQty: "20.00" },
          { orderNo: "SO-001", itemCode: "SKU-002", pendingQty: "10.00" },
          { orderNo: "SO-001", itemCode: "SKU-003", pendingQty: "10.00" }
        ]
      ).map((item) => item.orderLineKey)
    ).toEqual([
      "SO-001::SKU-001",
      "SO-001::SKU-002",
      "SO-001::SKU-003"
    ]);
  });

  it("应按待补齐部分覆盖已就绪三组返回草稿订单行分段结果", () => {
    const groups = groupDeliveryDraftOrderLinesByPriority(
      [
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          allocations: [{ batchNo: "", quantity: "" }],
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-001 发货批次 1",
              allocations: [{ batchNo: "", quantity: "" }]
            }
          ]
        },
        {
          orderLineKey: "SO-001::SKU-002",
          batchLotOrderFilter: "SO-001",
          allocations: [{ batchNo: "REC-LOT-02", quantity: "8.00" }],
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-002::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-002 发货批次 1",
              allocations: [{ batchNo: "REC-LOT-02", quantity: "8.00" }]
            }
          ]
        },
        {
          orderLineKey: "SO-001::SKU-003",
          batchLotOrderFilter: "SO-001",
          allocations: [{ batchNo: "REC-LOT-03", quantity: "10.00" }],
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-003::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-003 发货批次 1",
              allocations: [{ batchNo: "REC-LOT-03", quantity: "10.00" }]
            }
          ]
        }
      ],
      [
        { orderNo: "SO-001", itemCode: "SKU-001", pendingQty: "20.00" },
        { orderNo: "SO-001", itemCode: "SKU-002", pendingQty: "10.00" },
        { orderNo: "SO-001", itemCode: "SKU-003", pendingQty: "10.00" }
      ]
    );

    expect(groups.map((group) => group.key)).toEqual([
      "UNREADY",
      "PARTIAL",
      "READY"
    ]);
    expect(groups.map((group) => group.items.map((item) => item.orderLineKey))).toEqual([
      ["SO-001::SKU-001"],
      ["SO-001::SKU-002"],
      ["SO-001::SKU-003"]
    ]);
  });

  it("应汇总订单行分组的条目数缺口和可提交批次数", () => {
    expect(
      summarizeDeliveryDraftOrderLineGroup(
        [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            allocations: [{ batchNo: "", quantity: "" }],
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-001::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-001 发货批次 1",
                allocations: [{ batchNo: "", quantity: "" }]
              }
            ]
          },
          {
            orderLineKey: "SO-001::SKU-002",
            batchLotOrderFilter: "SO-001",
            allocations: [{ batchNo: "REC-LOT-02", quantity: "8.00" }],
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-002::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-002 发货批次 1",
                allocations: [{ batchNo: "REC-LOT-02", quantity: "8.00" }]
              }
            ]
          }
        ],
        [
          { orderNo: "SO-001", itemCode: "SKU-001", pendingQty: "20.00" },
          { orderNo: "SO-001", itemCode: "SKU-002", pendingQty: "10.00" }
        ]
      )
    ).toEqual({
      orderLineCount: "2",
      totalUncoveredQty: "22.00",
      totalReadyBatchCount: "1"
    });
  });

  it("应在批量提交后仅保留失败订单行草稿", () => {
    const currentDraft = {
      draftKey: "SO-001::SKU-001::v1",
      draftVersion: 1,
      isPrimary: true,
      orderNo: "SO-001",
      productName: "法兰绒",
      colorName: "灰色",
      pendingQty: "120.00",
      itemCode: "SKU-001",
      batchLotOrderFilter: "SO-001",
      deliveryNo: "",
      label: "SO-001 发货草稿 V1",
      allocations: [{ batchNo: "", quantity: "" }],
      submittedOrderLineCount: 0,
      orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
      activeOrderLineKey: "SO-001::SKU-001",
      orderLineDrafts: [
        {
          orderLineKey: "SO-001::SKU-001",
          deliveryNo: "DO-001",
          batchLotOrderFilter: "SO-001",
          allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
        },
        {
          orderLineKey: "SO-001::SKU-002",
          deliveryNo: "",
          batchLotOrderFilter: "SO-001",
          allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }]
        }
      ]
    };

    const failedOrderLineKeys = new Set(["SO-001::SKU-002"]);

    expect(retainDeliveryDraftOrderLines(currentDraft, failedOrderLineKeys)).toEqual({
      draftKey: "SO-001::SKU-001::v1",
      draftVersion: 1,
      isPrimary: true,
      orderNo: "SO-001",
      productName: "法兰绒",
      colorName: "灰色",
      pendingQty: "120.00",
      itemCode: "SKU-001",
      batchLotOrderFilter: "SO-001",
      deliveryNo: "",
      label: "SO-001 发货草稿 V1",
      allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }],
      submittedOrderLineCount: 1,
      orderLineKeys: ["SO-001::SKU-002"],
      activeOrderLineKey: "SO-001::SKU-002",
      orderLineDrafts: [
        {
          orderLineKey: "SO-001::SKU-002",
          activeBatchDraftKey: "SO-001::SKU-002::batch1",
          deliveryNo: "",
          batchLotOrderFilter: "SO-001",
        batchDrafts: [
          {
            batchDraftKey: "SO-001::SKU-002::batch1",
            batchDraftVersion: 1,
            label: "SO-001::SKU-002 发货批次 1",
            lastSubmitStatus: null,
            lastSubmitMessage: "",
            deliveryNo: "",
            allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }]
          }
        ],
          allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }]
        }
      ]
    });
  });

  it("应把跨订单草稿按订单拆成多次批量发货载荷", () => {
    expect(
      buildDeliveryDraftBatchSubmissions(
        {
          orderNo: "SO-001",
          orderLineDrafts: [
            {
              orderLineKey: "SO-001::SKU-001",
              deliveryNo: "DO-001",
              batchLotOrderFilter: "SO-001",
              allocations: [{ batchNo: "BATCH-001", quantity: "20" }]
            },
            {
              orderLineKey: "SO-002::SKU-003",
              deliveryNo: "",
              batchLotOrderFilter: "SO-002",
              allocations: [{ batchNo: "BATCH-003", quantity: "15" }]
            }
          ]
        },
        [
          ...pendingOrders,
          {
            orderNo: "SO-002",
            itemCode: "SKU-003",
            pendingQty: "30.00"
          }
        ],
        [
          ...availableBatchLots,
          {
            batchNo: "BATCH-003",
            itemCode: "SKU-003",
            availableQty: "15.00"
          }
        ]
      )
    ).toEqual([
      {
        requestNo: buildDeliveryDraftBatchRequestNo({
          orderNo: "SO-001",
          lines: [
            {
              deliveryNo: "DO-001",
              itemCode: "SKU-001",
              allocations: [{ batchNo: "BATCH-001", quantity: "20" }]
            }
          ]
        }),
        orderNo: "SO-001",
        lines: [
          {
            deliveryNo: "DO-001",
            itemCode: "SKU-001",
            allocations: [{ batchNo: "BATCH-001", quantity: "20" }]
          }
        ]
      },
      {
        requestNo: buildDeliveryDraftBatchRequestNo({
          orderNo: "SO-002",
          lines: [
            {
              itemCode: "SKU-003",
              allocations: [{ batchNo: "BATCH-003", quantity: "15" }]
            }
          ]
        }),
        orderNo: "SO-002",
        lines: [
          {
            itemCode: "SKU-003",
            allocations: [{ batchNo: "BATCH-003", quantity: "15" }]
          }
        ]
      }
    ]);
  });

  it("应在当前订单行仍有后续批次草稿时保留该订单行并推进到下一批次", () => {
    const currentDraft = {
      draftKey: "SO-001::SKU-001::v1",
      draftVersion: 1,
      isPrimary: true,
      orderNo: "SO-001",
      productName: "法兰绒",
      colorName: "灰色",
      pendingQty: "120.00",
      itemCode: "SKU-001",
      batchLotOrderFilter: "SO-001",
      deliveryNo: "",
      label: "SO-001 发货草稿 V1",
      allocations: [{ batchNo: "", quantity: "" }],
      submittedOrderLineCount: 0,
      orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
      activeOrderLineKey: "SO-001::SKU-001",
      orderLineDrafts: [
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-001::batch1",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-001 发货批次 1",
              deliveryNo: "DO-001",
              allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
            },
            {
              batchDraftKey: "SO-001::SKU-001::batch2",
              batchDraftVersion: 2,
              label: "SO-001::SKU-001 发货批次 2",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
            }
          ],
          deliveryNo: "DO-001",
          allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
        },
        {
          orderLineKey: "SO-001::SKU-002",
          deliveryNo: "",
          batchLotOrderFilter: "SO-001",
          allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }]
        }
      ]
    };

    expect(retainDeliveryDraftOrderLines(currentDraft, new Set())).toEqual({
      draftKey: "SO-001::SKU-001::v1",
      draftVersion: 1,
      isPrimary: true,
      orderNo: "SO-001",
      productName: "法兰绒",
      colorName: "灰色",
      pendingQty: "120.00",
      itemCode: "SKU-001",
      batchLotOrderFilter: "SO-001",
      deliveryNo: "",
      label: "SO-001 发货草稿 V1",
      allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }],
      submittedOrderLineCount: 1,
      orderLineKeys: ["SO-001::SKU-001"],
      activeOrderLineKey: "SO-001::SKU-001",
      orderLineDrafts: [
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-001::batch2",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch2",
              batchDraftVersion: 2,
              label: "SO-001::SKU-001 发货批次 2",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
            }
          ],
          deliveryNo: "",
          allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
        }
      ]
    });
  });

  it("应为当前订单行的多批次草稿构建串行提交计划", () => {
    expect(
      buildDeliveryOrderLineBatchSubmissionPlan(
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-001::batch1",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-001 发货批次 1",
              deliveryNo: "DO-001",
              allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
            },
            {
              batchDraftKey: "SO-001::SKU-001::batch2",
              batchDraftVersion: 2,
              label: "SO-001::SKU-001 发货批次 2",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
            }
          ],
          deliveryNo: "DO-001",
          allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
        },
        [
          ...pendingOrders,
          {
            orderNo: "SO-001",
            itemCode: "SKU-001",
            pendingQty: "60.00"
          }
        ],
        [
          { batchNo: "BATCH-001", itemCode: "SKU-001", availableQty: "30.00" },
          { batchNo: "BATCH-009", itemCode: "SKU-001", availableQty: "20.00" }
        ]
      )
    ).toEqual([
      {
        batchDraftKey: "SO-001::SKU-001::batch1",
        payload: {
          requestNo: buildSingleDeliveryRequestNo({
            orderLineKey: "SO-001::SKU-001",
            deliveryNo: "DO-001",
            allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
          }),
          deliveryNo: "DO-001",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
        }
      },
      {
        batchDraftKey: "SO-001::SKU-001::batch2",
        payload: {
          requestNo: buildSingleDeliveryRequestNo({
            orderLineKey: "SO-001::SKU-001",
            allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
          }),
          orderNo: "SO-001",
          itemCode: "SKU-001",
          allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
        }
      }
    ]);
  });

  it("应在当前订单行全部批次提交后仅保留该订单行的后续批次", () => {
    const currentDraft = {
      draftKey: "SO-001::SKU-001::v1",
      draftVersion: 1,
      isPrimary: true,
      orderNo: "SO-001",
      productName: "法兰绒",
      colorName: "灰色",
      pendingQty: "120.00",
      itemCode: "SKU-001",
      batchLotOrderFilter: "SO-001",
      deliveryNo: "",
      label: "SO-001 发货草稿 V1",
      allocations: [{ batchNo: "", quantity: "" }],
      submittedOrderLineCount: 0,
      orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
      activeOrderLineKey: "SO-001::SKU-001",
      orderLineDrafts: [
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-001::batch1",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-001 发货批次 1",
              deliveryNo: "DO-001",
              allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
            },
            {
              batchDraftKey: "SO-001::SKU-001::batch2",
              batchDraftVersion: 2,
              label: "SO-001::SKU-001 发货批次 2",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
            }
          ],
          deliveryNo: "DO-001",
          allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
        },
        {
          orderLineKey: "SO-001::SKU-002",
          deliveryNo: "",
          batchLotOrderFilter: "SO-001",
          allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }]
        }
      ]
    };

    expect(retainDeliveryDraftOrderLines(currentDraft, new Set())).toEqual({
      draftKey: "SO-001::SKU-001::v1",
      draftVersion: 1,
      isPrimary: true,
      orderNo: "SO-001",
      productName: "法兰绒",
      colorName: "灰色",
      pendingQty: "120.00",
      itemCode: "SKU-001",
      batchLotOrderFilter: "SO-001",
      deliveryNo: "",
      label: "SO-001 发货草稿 V1",
      allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }],
      submittedOrderLineCount: 1,
      orderLineKeys: ["SO-001::SKU-001"],
      activeOrderLineKey: "SO-001::SKU-001",
      orderLineDrafts: [
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-001::batch2",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch2",
              batchDraftVersion: 2,
              label: "SO-001::SKU-001 发货批次 2",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
            }
          ],
          deliveryNo: "",
          allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
        }
      ]
    });
  });

  it("应在当前订单行全部批次提交后保留同草稿内其他订单行", () => {
    const currentDraft = {
      draftKey: "SO-001::SKU-001::v1",
      draftVersion: 1,
      isPrimary: true,
      orderNo: "SO-001",
      productName: "法兰绒",
      colorName: "灰色",
      pendingQty: "120.00",
      itemCode: "SKU-001",
      batchLotOrderFilter: "SO-001",
      deliveryNo: "",
      label: "SO-001 发货草稿 V1",
      allocations: [{ batchNo: "", quantity: "" }],
      submittedOrderLineCount: 0,
      orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
      activeOrderLineKey: "SO-001::SKU-001",
      orderLineDrafts: [
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-001::batch1",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-001 发货批次 1",
              deliveryNo: "DO-001",
              allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
            },
            {
              batchDraftKey: "SO-001::SKU-001::batch2",
              batchDraftVersion: 2,
              label: "SO-001::SKU-001 发货批次 2",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
            }
          ],
          deliveryNo: "DO-001",
          allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
        },
        {
          orderLineKey: "SO-001::SKU-002",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-002::batch1",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-002::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-002 发货批次 1",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }]
            }
          ],
          deliveryNo: "",
          allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }]
        }
      ]
    };

    expect(retainDeliveryDraftAfterOrderLineBatchSubmission(currentDraft, "SO-001::SKU-001")).toEqual({
      draftKey: "SO-001::SKU-001::v1",
      draftVersion: 1,
      isPrimary: true,
      orderNo: "SO-001",
      productName: "法兰绒",
      colorName: "灰色",
      pendingQty: "120.00",
      itemCode: "SKU-001",
      batchLotOrderFilter: "SO-001",
      deliveryNo: "",
      label: "SO-001 发货草稿 V1",
      allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }],
      submittedOrderLineCount: 1,
      orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
      activeOrderLineKey: "SO-001::SKU-001",
      orderLineDrafts: [
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-001::batch2",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch2",
              batchDraftVersion: 2,
              label: "SO-001::SKU-001 发货批次 2",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
            }
          ],
          deliveryNo: "",
          allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
        },
        {
          orderLineKey: "SO-001::SKU-002",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-002::batch1",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-002::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-002 发货批次 1",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }]
            }
          ],
          deliveryNo: "",
          allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }]
        }
      ]
    });
  });

  it("应在当前订单行部分批次失败时仅保留失败批次并保留其他订单行", () => {
    const currentDraft = {
      draftKey: "SO-001::SKU-001::v1",
      draftVersion: 1,
      isPrimary: true,
      orderNo: "SO-001",
      productName: "法兰绒",
      colorName: "灰色",
      pendingQty: "120.00",
      itemCode: "SKU-001",
      batchLotOrderFilter: "SO-001",
      deliveryNo: "",
      label: "SO-001 发货草稿 V1",
      allocations: [{ batchNo: "", quantity: "" }],
      submittedOrderLineCount: 0,
      orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
      activeOrderLineKey: "SO-001::SKU-001",
      orderLineDrafts: [
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-001::batch1",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-001 发货批次 1",
              deliveryNo: "DO-001",
              allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
            },
            {
              batchDraftKey: "SO-001::SKU-001::batch2",
              batchDraftVersion: 2,
              label: "SO-001::SKU-001 发货批次 2",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
            }
          ],
          deliveryNo: "DO-001",
          allocations: [{ batchNo: "BATCH-001", quantity: "20.00" }]
        },
        {
          orderLineKey: "SO-001::SKU-002",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-002::batch1",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-002::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-002 发货批次 1",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }]
            }
          ],
          deliveryNo: "",
          allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }]
        }
      ]
    };

    expect(
      retainDeliveryDraftAfterOrderLineBatchSubmission(
        currentDraft,
        "SO-001::SKU-001",
        new Set(["SO-001::SKU-001::batch2"])
      )
    ).toEqual({
      draftKey: "SO-001::SKU-001::v1",
      draftVersion: 1,
      isPrimary: true,
      orderNo: "SO-001",
      productName: "法兰绒",
      colorName: "灰色",
      pendingQty: "120.00",
      itemCode: "SKU-001",
      batchLotOrderFilter: "SO-001",
      deliveryNo: "",
      label: "SO-001 发货草稿 V1",
      allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }],
      submittedOrderLineCount: 0,
      orderLineKeys: ["SO-001::SKU-001", "SO-001::SKU-002"],
      activeOrderLineKey: "SO-001::SKU-001",
      orderLineDrafts: [
        {
          orderLineKey: "SO-001::SKU-001",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-001::batch2",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-001::batch2",
              batchDraftVersion: 2,
              label: "SO-001::SKU-001 发货批次 2",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
            }
          ],
          deliveryNo: "",
          allocations: [{ batchNo: "BATCH-009", quantity: "12.00" }]
        },
        {
          orderLineKey: "SO-001::SKU-002",
          batchLotOrderFilter: "SO-001",
          activeBatchDraftKey: "SO-001::SKU-002::batch1",
          batchDrafts: [
            {
              batchDraftKey: "SO-001::SKU-002::batch1",
              batchDraftVersion: 1,
              label: "SO-001::SKU-002 发货批次 1",
              deliveryNo: "",
              allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }]
            }
          ],
          deliveryNo: "",
          allocations: [{ batchNo: "BATCH-002", quantity: "25.00" }]
        }
      ]
    });
  });

  it("应拒绝超过当前订单行待发数量的提交", () => {
    const form: DeliveryOrderFormState = {
      deliveryNo: "DO-001",
      orderLineKey: "SO-001::SKU-002",
      allocations: [{ batchNo: "BATCH-002", quantity: "45" }]
    };

    expect(() => buildDeliveryOrderSubmission(form, pendingOrders, availableBatchLots)).toThrowError(
      "本次发货数量不能超过订单待发数量"
    );
  });

  it("应拒绝重复选择同一缸号", () => {
    const form: DeliveryOrderFormState = {
      deliveryNo: "DO-001",
      orderLineKey: "SO-001::SKU-001",
      allocations: [
        { batchNo: "BATCH-001", quantity: "10" },
        { batchNo: "BATCH-001", quantity: "5" }
      ]
    };

    expect(() => buildDeliveryOrderSubmission(form, pendingOrders, availableBatchLots)).toThrowError(
      "同一缸号不能重复分配"
    );
  });

  it("应拒绝单缸发货数量超过当前可发数量", () => {
    const form: DeliveryOrderFormState = {
      deliveryNo: "DO-001",
      orderLineKey: "SO-001::SKU-002",
      allocations: [{ batchNo: "BATCH-002", quantity: "26" }]
    };

    expect(() => buildDeliveryOrderSubmission(form, pendingOrders, availableBatchLots)).toThrowError(
      "缸号 BATCH-002 的发货数量不能超过当前可发数量 25.00"
    );
  });

  it("应计算快捷带入数量并标记是否仍需补下一行", () => {
    expect(
      calculateDeliveryQuickFill({
        availableQty: "30.00",
        pendingQty: "80.00",
        allocatedQty: 0,
        currentAllocationQty: ""
      })
    ).toEqual({
      quantity: "30.00",
      hasRemainingPendingQty: true
    });

    expect(
      calculateDeliveryQuickFill({
        availableQty: "30.00",
        pendingQty: "20.00",
        allocatedQty: 0,
        currentAllocationQty: ""
      })
    ).toEqual({
      quantity: "20.00",
      hasRemainingPendingQty: false
    });
  });

  it("应按可发缸号顺序生成整单智能分配建议", () => {
    expect(
      buildSuggestedDeliveryAllocations("60.00", [
        { batchNo: "BATCH-001", itemCode: "SKU-001", availableQty: "30.00" },
        { batchNo: "BATCH-002", itemCode: "SKU-001", availableQty: "20.00" },
        { batchNo: "BATCH-003", itemCode: "SKU-001", availableQty: "15.00" }
      ])
    ).toEqual([
      { batchNo: "BATCH-001", quantity: "30.00" },
      { batchNo: "BATCH-002", quantity: "20.00" },
      { batchNo: "BATCH-003", quantity: "10.00" }
    ]);

    expect(
      buildSuggestedDeliveryAllocations("0.00", [
        { batchNo: "BATCH-001", itemCode: "SKU-001", availableQty: "30.00" }
      ])
    ).toEqual([]);
  });

  it("应支持按入库时间优先排序智能分配建议", () => {
    const sortMode: DeliveryAllocationSortMode = "INBOUND_AT_ASC";

    expect(
      buildSuggestedDeliveryAllocations(
        "40.00",
        [
          { batchNo: "BATCH-003", itemCode: "SKU-001", availableQty: "10.00", inboundAt: "2026-06-03T10:00:00" },
          { batchNo: "BATCH-001", itemCode: "SKU-001", availableQty: "15.00", inboundAt: "2026-06-01T10:00:00" },
          { batchNo: "BATCH-002", itemCode: "SKU-001", availableQty: "20.00", inboundAt: "2026-06-02T10:00:00" }
        ],
        sortMode
      )
    ).toEqual([
      { batchNo: "BATCH-001", quantity: "15.00" },
      { batchNo: "BATCH-002", quantity: "20.00" },
      { batchNo: "BATCH-003", quantity: "5.00" }
    ]);
  });

  it("应能按键值找到对应的待发订单行", () => {
    expect(findDeliveryPendingOrderByKey(pendingOrders, "SO-001::SKU-001")).toEqual(
      pendingOrders[0]
    );
    expect(findDeliveryPendingOrderByKey(pendingOrders, "SO-404::SKU-404")).toBeNull();
  });
});
