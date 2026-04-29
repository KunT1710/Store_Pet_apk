import { Request, Response } from 'express';
import Review from '../models/Review';
import Customer from '../models/Customer';
import { AuthRequest } from '../middleware/auth';

// ============================
// Helper
// ============================
const getCustomerId = async (userId: string): Promise<string | null> => {
  const customer = await Customer.findOne({ user_id: userId });
  return customer ? customer._id.toString() : null;
};

// ============================
// REVIEWS
// ============================

/**
 * Lấy danh sách đánh giá
 * GET /api/reviews
 */
export const getReviews = async (req: Request, res: Response): Promise<void> => {
  try {
    const { serviceId, rating } = req.query;
    let query: any = {};

    if (serviceId) query.service_id = serviceId;
    if (rating) query.rating = { $gte: parseInt(rating as string) };

    const reviews = await Review.find(query)
      .populate('customer_id', 'user_id')
      .populate('service_id', 'name')
      .populate('pet_id', 'name')
      .sort({ created_at: -1 });

    res.json({ data: reviews });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy đánh giá theo service
 * GET /api/reviews/service/:serviceId
 */
export const getServiceReviews = async (req: Request, res: Response): Promise<void> => {
  try {
    const reviews = await Review.find({ service_id: req.params.serviceId })
      .populate('customer_id', 'user_id')
      .populate('pet_id', 'name')
      .sort({ created_at: -1 });

    res.json({ data: reviews });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy đánh giá của customer hiện tại
 * GET /api/reviews/my
 */
export const getMyReviews = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const customerId = await getCustomerId(req.user?.id || '');
    if (!customerId) {
      res.status(404).json({ message: 'Không tìm thấy thông tin khách hàng' });
      return;
    }

    const reviews = await Review.find({ customer_id: customerId })
      .populate('service_id', 'name')
      .populate('pet_id', 'name')
      .sort({ created_at: -1 });

    res.json({ data: reviews });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy đánh giá theo ID
 * GET /api/reviews/:id
 */
export const getReviewById = async (req: Request, res: Response): Promise<void> => {
  try {
    const review = await Review.findById(req.params.id)
      .populate('customer_id')
      .populate('service_id', 'name')
      .populate('pet_id', 'name');

    if (!review) {
      res.status(404).json({ message: 'Không tìm thấy đánh giá' });
      return;
    }

    res.json({ data: review });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Tạo đánh giá mới
 * POST /api/reviews
 */
export const createReview = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const customerId = await getCustomerId(req.user?.id || '');
    if (!customerId) {
      res.status(404).json({ message: 'Không tìm thấy thông tin khách hàng' });
      return;
    }

    const { service_id, pet_id, rating, comment } = req.body;

    // Kiểm tra đã đánh giá chưa
    const existing = await Review.findOne({ customer_id: customerId, service_id });
    if (existing) {
      res.status(400).json({ message: 'Bạn đã đánh giá dịch vụ này' });
      return;
    }

    const review = await Review.create({
      customer_id: customerId,
      service_id,
      pet_id,
      rating,
      comment,
    });

    res.status(201).json({ data: review });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Xóa đánh giá (Admin)
 * DELETE /api/reviews/:id
 */
export const deleteReview = async (req: Request, res: Response): Promise<void> => {
  try {
    const review = await Review.findByIdAndDelete(req.params.id);

    if (!review) {
      res.status(404).json({ message: 'Không tìm thấy đánh giá' });
      return;
    }

    res.json({ message: 'Xóa đánh giá thành công' });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy thống kê rating của service
 * GET /api/reviews/service/:serviceId/stats
 */
export const getServiceRatingStats = async (req: Request, res: Response): Promise<void> => {
  try {
    const reviews = await Review.find({ service_id: req.params.serviceId });

    const totalReviews = reviews.length;
    if (totalReviews === 0) {
      res.json({
        data: {
          averageRating: 0,
          totalReviews: 0,
          fiveStars: 0,
          fourStars: 0,
          threeStars: 0,
          twoStars: 0,
          oneStar: 0,
        },
      });
      return;
    }

    const avgRating = reviews.reduce((sum, r) => sum + r.rating, 0) / totalReviews;
    const stats = {
      averageRating: Math.round(avgRating * 10) / 10,
      totalReviews,
      fiveStars: reviews.filter((r) => r.rating === 5).length,
      fourStars: reviews.filter((r) => r.rating === 4).length,
      threeStars: reviews.filter((r) => r.rating === 3).length,
      twoStars: reviews.filter((r) => r.rating === 2).length,
      oneStar: reviews.filter((r) => r.rating === 1).length,
    };

    res.json({ data: stats });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};
