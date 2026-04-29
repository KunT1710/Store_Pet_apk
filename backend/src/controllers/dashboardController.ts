import { Request, Response } from 'express';
import Order from '../models/Order';
import OrderItem from '../models/OrderItem';
import Product from '../models/Product';
import Appointment from '../models/Appointment';
import Review from '../models/Review';
import Service from '../models/Service';
import Customer from '../models/Customer';
import Pet from '../models/Pet';

// ============================
// DASHBOARD
// ============================

/**
 * Lấy tổng quan dashboard
 * GET /api/dashboard
 */
export const getDashboardSummary = async (_req: Request, res: Response): Promise<void> => {
  try {
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const tomorrow = new Date(today);
    tomorrow.setDate(tomorrow.getDate() + 1);

    // Đếm số liệu
    const [totalOrders, todayOrders, totalCustomers, todayAppointments, lowStockProducts, pendingOrders] = await Promise.all([
      Order.countDocuments(),
      Order.countDocuments({ created_at: { $gte: today, $lt: tomorrow } }),
      Customer.countDocuments(),
      Appointment.countDocuments({
        appointment_date: { $gte: today, $lt: tomorrow },
        status: { $ne: 'cancelled' },
      }),
      Product.countDocuments({ stock_quantity: { $lte: 5 }, is_active: true }),
      Order.countDocuments({ status: 'pending' }),
    ]);

    // Tính doanh thu
    const revenueResult = await Order.aggregate([
      { $match: { payment_status: 'paid' } },
      { $group: { _id: null, total: { $sum: '$total_amount' } } },
    ]);
    const totalRevenue = revenueResult.length > 0 ? revenueResult[0].total : 0;

    res.json({
      data: {
        totalOrders,
        todayOrders,
        totalCustomers,
        todayAppointments,
        lowStockProducts,
        pendingOrders,
        totalRevenue,
      },
    });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy thống kê doanh thu theo period
 * GET /api/dashboard/revenue?period=day|week|month|year
 */
export const getRevenueStats = async (req: Request, res: Response): Promise<void> => {
  try {
    const { period = 'day' } = req.query;
    const now = new Date();
    let startDate: Date;

    switch (period) {
      case 'week':
        startDate = new Date(now.setDate(now.getDate() - 7));
        break;
      case 'month':
        startDate = new Date(now.setMonth(now.getMonth() - 1));
        break;
      case 'year':
        startDate = new Date(now.setFullYear(now.getFullYear() - 1));
        break;
      default:
        startDate = new Date(now.setDate(now.getDate() - 30));
    }

    const revenue = await Order.aggregate([
      {
        $match: {
          payment_status: 'paid',
          created_at: { $gte: startDate },
        },
      },
      {
        $group: {
          _id: {
            $dateToString: { format: '%Y-%m-%d', date: '$created_at' },
          },
          revenue: { $sum: '$total_amount' },
          orders: { $sum: 1 },
        },
      },
      { $sort: { _id: 1 } },
    ]);

    res.json({ data: revenue });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy top sản phẩm bán chạy
 * GET /api/dashboard/top-products?limit=10
 */
export const getTopProducts = async (req: Request, res: Response): Promise<void> => {
  try {
    const limit = parseInt(req.query.limit as string) || 10;

    const topProducts = await OrderItem.aggregate([
      { $match: { item_type: 'product' } },
      {
        $group: {
          _id: '$item_id',
          soldQuantity: { $sum: '$quantity' },
          revenue: { $sum: '$total_price' },
        },
      },
      { $sort: { soldQuantity: -1 } },
      { $limit: limit },
      {
        $lookup: {
          from: 'products',
          localField: '_id',
          foreignField: '_id',
          as: 'product',
        },
      },
      { $unwind: '$product' },
    ]);

    res.json({ data: topProducts });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy top dịch vụ được sử dụng nhiều nhất
 * GET /api/dashboard/top-services?limit=10
 */
export const getTopServices = async (req: Request, res: Response): Promise<void> => {
  try {
    const limit = parseInt(req.query.limit as string) || 10;

    const topServices = await OrderItem.aggregate([
      { $match: { item_type: 'service' } },
      {
        $group: {
          _id: '$item_id',
          bookingCount: { $sum: '$quantity' },
          revenue: { $sum: '$total_price' },
        },
      },
      { $sort: { bookingCount: -1 } },
      { $limit: limit },
      {
        $lookup: {
          from: 'services',
          localField: '_id',
          foreignField: '_id',
          as: 'service',
        },
      },
      { $unwind: '$service' },
    ]);

    res.json({ data: topServices });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy sản phẩm sắp hết hàng
 * GET /api/dashboard/low-stock?limit=10
 */
export const getLowStockProducts = async (req: Request, res: Response): Promise<void> => {
  try {
    const limit = parseInt(req.query.limit as string) || 10;

    const products = await Product.find({
      stock_quantity: { $lte: 10 },
      is_active: true,
    })
      .populate('category_id', 'name')
      .sort({ stock_quantity: 1 })
      .limit(limit);

    res.json({ data: products });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy đơn hàng gần đây
 * GET /api/orders/recent?limit=10
 */
export const getRecentOrders = async (req: Request, res: Response): Promise<void> => {
  try {
    const limit = parseInt(req.query.limit as string) || 10;

    const orders = await Order.find()
      .populate('customer_id', 'user_id')
      .populate('pet_id', 'name')
      .sort({ created_at: -1 })
      .limit(limit);

    res.json({ data: orders });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};
