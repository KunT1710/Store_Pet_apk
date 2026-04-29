import { Router } from 'express';
import { authenticate, authorize } from '../middleware/auth';
import * as orderController from '../controllers/orderController';
import { getRecentOrders } from '../controllers/dashboardController';

const router = Router();

// Static routes MUST come before parameterized routes (:id)
// Customer routes
router.get('/orders/my', authenticate, orderController.getMyOrders);

// Recent orders (for dashboard) - must be before /orders/:id
router.get('/orders/recent', authenticate, getRecentOrders);

// Admin/Staff routes
router.get('/orders', authenticate, orderController.getOrders);
router.post('/orders', authenticate, orderController.createOrder);

// Parameterized routes - AFTER static routes
router.get('/orders/:id', authenticate, orderController.getOrderById);
router.put('/orders/:id/status', authenticate, authorize('admin', 'staff'), orderController.updateOrderStatus);
router.put('/orders/:id/cancel', authenticate, orderController.cancelOrder);

// Order items
router.get('/orders/:id/items', authenticate, orderController.getOrderItems);

// Payments
router.post('/payments', authenticate, orderController.createPayment);
router.get('/payments/order/:orderId', authenticate, orderController.getPaymentByOrder);

export default router;
