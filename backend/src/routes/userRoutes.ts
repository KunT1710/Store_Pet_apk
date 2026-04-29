import { Router } from 'express';
import { authenticate, authorize } from '../middleware/auth';
import * as userController from '../controllers/userController';

const router = Router();

// Profile routes (authenticate required)
router.put('/auth/profile', authenticate, userController.updateProfile);
router.put('/auth/change-password', authenticate, userController.changePassword);
router.post('/auth/logout', authenticate, userController.logout);

// Customer routes (Admin)
router.get('/customers', authenticate, authorize('admin'), userController.getCustomers);
router.get('/customers/:id', authenticate, userController.getCustomerById);

// Staff routes (Admin)
router.get('/staff', authenticate, authorize('admin'), userController.getStaff);
router.get('/staff/:id', authenticate, userController.getStaffById);
router.put('/staff/:id', authenticate, authorize('admin'), userController.updateStaff);
router.put('/staff/:id/toggle-active', authenticate, authorize('admin'), userController.toggleStaffActive);

export default router;
