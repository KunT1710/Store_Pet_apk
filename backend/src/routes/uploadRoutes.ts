import { Router } from 'express';
import { authenticate, authorize } from '../middleware/auth';
import * as uploadController from '../controllers/uploadController';

const router = Router();

// Upload routes
router.post('/upload/image', uploadController.uploadImage);
router.post('/upload/avatar', uploadController.uploadAvatar);
router.post('/upload/pet', uploadController.uploadPetImage);
router.post('/upload/product', uploadController.uploadProductImage);
router.delete('/upload/:publicId', authenticate, authorize('admin'), uploadController.deleteImage);

export default router;
