package com.textile.erp.auth;

import com.textile.erp.api.ApiException;
import com.textile.erp.infrastructure.persistence.BatchLotEntityRepository;
import com.textile.erp.infrastructure.persistence.ProductionTaskEntityRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AuthorizationService {

    private static final String ACCESS_DENIED_MESSAGE = "没有访问该资源的权限";
    private static final String PERMISSION_DENIED_CODE = "PERMISSION_DENIED";
    private static final String SALES_ORDER_CREATE_PERMISSION = "sales-order:create";
    private static final String PRODUCTION_TASK_REPORT_PERMISSION = "production-task:report-process";
    private static final String DELIVERY_ORDER_CREATE_PERMISSION = "delivery-order:create";
    private static final String CLERK_ROLE_CODE = "CLERK";

    private final CurrentUserAccessor currentUserAccessor;
    private final ProductionTaskEntityRepository productionTasks;
    private final BatchLotEntityRepository batchLots;

    public AuthorizationService(
            CurrentUserAccessor currentUserAccessor,
            ProductionTaskEntityRepository productionTasks,
            BatchLotEntityRepository batchLots) {
        this.currentUserAccessor = currentUserAccessor;
        this.productionTasks = productionTasks;
        this.batchLots = batchLots;
    }

    public AuthenticatedUser currentUser() {
        return currentUserAccessor.require();
    }

    public void requirePermission(String permissionCode) {
        AuthenticatedUser user = currentUser();
        if (!user.hasPermission(permissionCode)) {
            throw new ApiException(HttpStatus.FORBIDDEN, PERMISSION_DENIED_CODE, ACCESS_DENIED_MESSAGE);
        }
    }

    public void requireAnyPermission(String... permissionCodes) {
        AuthenticatedUser user = currentUser();
        if (!user.hasAnyPermission(permissionCodes)) {
            throw new ApiException(HttpStatus.FORBIDDEN, PERMISSION_DENIED_CODE, ACCESS_DENIED_MESSAGE);
        }
    }

    public void assertSalespersonScope(String salesperson) {
        AuthenticatedUser user = currentUser();
        if (user.superAdmin()) {
            return;
        }
        if (user.hasPermission(SALES_ORDER_CREATE_PERMISSION) && salesperson.equals(user.displayName())) {
            return;
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "DATA_SCOPE_DENIED", "不能操作他人的销售订单");
    }

    public void assertTaskScope(String taskNo) {
        AuthenticatedUser user = currentUser();
        if (user.superAdmin()) {
            return;
        }
        if (!user.hasPermission(PRODUCTION_TASK_REPORT_PERMISSION)
                || productionTasks.countByTaskNoAndMerchandiser(taskNo, user.displayName()) == 0) {
            throw new ApiException(HttpStatus.FORBIDDEN, "DATA_SCOPE_DENIED", "不能操作他人的生产任务");
        }
    }

    public void assertWarehouseScope(String warehouseCode) {
        AuthenticatedUser user = currentUser();
        if (user.superAdmin()) {
            return;
        }
        if (user.warehouseCodes().contains(warehouseCode)) {
            return;
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "DATA_SCOPE_DENIED", "没有该仓库的数据权限");
    }

    public void assertBatchWarehouseScope(List<String> batchNos) {
        AuthenticatedUser user = currentUser();
        if (user.superAdmin()) {
            return;
        }
        if (user.roleCodes().contains(CLERK_ROLE_CODE) && user.hasPermission(DELIVERY_ORDER_CREATE_PERMISSION)) {
            return;
        }
        List<String> warehouseCodes = batchLots.findWarehouseCodesByBatchNos(batchNos);
        boolean denied = warehouseCodes.stream().anyMatch(code -> !user.warehouseCodes().contains(code));
        if (denied || warehouseCodes.size() != batchNos.size()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "DATA_SCOPE_DENIED", "存在无权操作的缸号仓库");
        }
    }
}
