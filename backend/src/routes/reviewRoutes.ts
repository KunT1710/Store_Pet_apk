import { Router } from 'express';
import { authenticate, authorize } from '../middleware/auth';
import * as reviewController from '../controllers/reviewController';

const router = Router();

// Public routes
router.get('/reviews/service/:serviceId', reviewController.getServiceReviews);
router.get('/reviews/service/:serviceId/stats', reviewController.getServiceRatingStats);

// Customer routes
router.get('/reviews/my', authenticate, reviewController.getMyReviews);
router.post('/reviews', authenticate, reviewController.createReview);

// Admin routes
router.get('/reviews', authenticate, authorize('admin'), reviewController.getReviews);
router.get('/reviews/:id', authenticate, reviewController.getReviewById);
router.delete('/reviews/:id', authenticate, authorize('admin'), reviewController.deleteReview);

export default router;
