import { Router } from 'express';
import { authenticate, authorize } from '../middleware/auth';
import * as serviceController from '../controllers/serviceController';

const router = Router();

// Public routes
router.get('/service-categories', serviceController.getCategories);
router.get('/services', serviceController.getServices);
router.get('/services/:id', serviceController.getServiceById);
router.get('/service-prices', serviceController.getServicePrices);
router.get('/service-pet-types/:serviceId', serviceController.getServicePetTypes);

// Admin routes
router.post('/services', authenticate, authorize('admin'), serviceController.createService);
router.put('/services/:id', authenticate, authorize('admin'), serviceController.updateService);
router.delete('/services/:id', authenticate, authorize('admin'), serviceController.deleteService);

export default router;
