import { Router } from 'express';
import { authenticate, authorize } from '../middleware/auth';
import * as productController from '../controllers/productController';

const router = Router();

// Public routes
router.get('/product-categories', productController.getCategories);
router.get('/products', productController.getProducts);
router.get('/products/:id', productController.getProductById);

// Admin routes
router.post('/products', authenticate, authorize('admin'), productController.createProduct);
router.put('/products/:id', authenticate, authorize('admin'), productController.updateProduct);
router.delete('/products/:id', authenticate, authorize('admin'), productController.deleteProduct);

export default router;
