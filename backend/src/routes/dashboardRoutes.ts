import { Router } from 'express';
import { authenticate, authorize } from '../middleware/auth';
import * as dashboardController from '../controllers/dashboardController';

const router = Router();

// Dashboard routes (Admin only)
router.get('/dashboard', authenticate, authorize('admin', 'staff'), dashboardController.getDashboardSummary);
router.get('/dashboard/revenue', authenticate, authorize('admin', 'staff'), dashboardController.getRevenueStats);
router.get('/dashboard/top-products', authenticate, authorize('admin', 'staff'), dashboardController.getTopProducts);
router.get('/dashboard/top-services', authenticate, authorize('admin', 'staff'), dashboardController.getTopServices);
router.get('/dashboard/low-stock', authenticate, authorize('admin', 'staff'), dashboardController.getLowStockProducts);

export default router;
