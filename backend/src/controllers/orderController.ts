import { Request, Response } from 'express';
import Order from '../models/Order';
import OrderItem from '../models/OrderItem';
import Payment from '../models/Payment';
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
// ORDERS
// ============================

/**
 * Lấy danh sách đơn hàng
 * GET /api/orders
 */
export const getOrders = async (req: Request, res: Response): Promise<void> => {
  try {
    const { status, paymentStatus } = req.query;
    let query: any = {};

    if (status) query.status = status;
    if (paymentStatus) query.payment_status = paymentStatus;

    const orders = await Order.find(query)
      .populate('customer_id', 'user_id')
      .populate('pet_id', 'name')
      .populate('staff_id', 'user_id')
      .sort({ created_at: -1 });

    res.json({ data: orders });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy đơn hàng của customer hiện tại
 * GET /api/orders/my
 */
export const getMyOrders = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const customerId = await getCustomerId(req.user?.id || '');
    if (!customerId) {
      res.status(404).json({ message: 'Không tìm thấy thông tin khách hàng' });
      return;
    }

    const orders = await Order.find({ customer_id: customerId })
      .populate('pet_id', 'name image')
      .populate('promotion_id', 'name discount_type discount_value')
      .sort({ created_at: -1 });

    // Populate order items for each order
    const ordersWithItems = await Promise.all(
      orders.map(async (order) => {
        const items = await OrderItem.find({ order_id: order._id });
        return { ...order.toObject(), items };
      })
    );

    res.json({ data: ordersWithItems });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy đơn hàng theo ID
 * GET /api/orders/:id
 */
export const getOrderById = async (req: Request, res: Response): Promise<void> => {
  try {
    const order = await Order.findById(req.params.id)
      .populate('customer_id')
      .populate('pet_id')
      .populate('staff_id', 'user_id')
      .populate('promotion_id');

    if (!order) {
      res.status(404).json({ message: 'Không tìm thấy đơn hàng' });
      return;
    }

    const items = await OrderItem.find({ order_id: order._id });
    res.json({ data: { ...order.toObject(), items } });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Tạo đơn hàng mới
 * POST /api/orders
 */
export const createOrder = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const customerId = await getCustomerId(req.user?.id || '');
    if (!customerId) {
      res.status(404).json({ message: 'Không tìm thấy thông tin khách hàng' });
      return;
    }

    const { pet_id, appointment_id, promotion_id, order_type, notes, items } = req.body;

    // Tính subtotal và total
    let subtotal = 0;
    if (items && items.length > 0) {
      subtotal = items.reduce((sum: number, item: any) => {
        return sum + (item.unit_price * item.quantity);
      }, 0);
    }

    // Tạo order
    const order = await Order.create({
      customer_id: customerId,
      pet_id,
      appointment_id,
      promotion_id,
      order_type,
      subtotal,
      discount_amount: 0,
      total_amount: subtotal,
      status: 'pending',
      payment_status: 'unpaid',
      notes,
    });

    // Tạo order items
    if (items && items.length > 0) {
      const orderItems = items.map((item: any) => ({
        order_id: order._id,
        item_type: item.item_type,
        item_id: item.item_id,
        item_name: item.item_name,
        quantity: item.quantity,
        unit_price: item.unit_price,
        total_price: item.unit_price * item.quantity,
        notes: item.notes,
      }));
      await OrderItem.insertMany(orderItems);
    }

    const populated = await Order.findById(order._id)
      .populate('pet_id', 'name')
      .populate('promotion_id');

    res.status(201).json({ data: populated });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Cập nhật trạng thái đơn hàng
 * PUT /api/orders/:id/status
 */
export const updateOrderStatus = async (req: Request, res: Response): Promise<void> => {
  try {
    const { status } = req.body;
    const validStatuses = ['pending', 'confirmed', 'processing', 'completed', 'cancelled'];

    if (!validStatuses.includes(status)) {
      res.status(400).json({ message: 'Trạng thái không hợp lệ' });
      return;
    }

    const order = await Order.findByIdAndUpdate(
      req.params.id,
      { status },
      { new: true }
    );

    if (!order) {
      res.status(404).json({ message: 'Không tìm thấy đơn hàng' });
      return;
    }

    res.json({ data: order });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Hủy đơn hàng
 * PUT /api/orders/:id/cancel
 */
export const cancelOrder = async (req: Request, res: Response): Promise<void> => {
  try {
    const { reason } = req.body;

    const order = await Order.findById(req.params.id);
    if (!order) {
      res.status(404).json({ message: 'Không tìm thấy đơn hàng' });
      return;
    }

    // Chỉ cho phép hủy đơn ở trạng thái pending
    if (order.status !== 'pending') {
      res.status(400).json({ message: 'Không thể hủy đơn hàng ở trạng thái này' });
      return;
    }

    order.status = 'cancelled';
    order.notes = (order.notes || '') + (reason ? `\nLý do hủy: ${reason}` : '');
    await order.save();

    res.json({ data: order });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

// ============================
// ORDER ITEMS
// ============================

/**
 * Lấy items của order
 * GET /api/orders/:id/items
 */
export const getOrderItems = async (req: Request, res: Response): Promise<void> => {
  try {
    const items = await OrderItem.find({ order_id: req.params.id });
    res.json({ data: items });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

// ============================
// PAYMENTS
// ============================

/**
 * Tạo thanh toán
 * POST /api/payments
 */
export const createPayment = async (req: Request, res: Response): Promise<void> => {
  try {
    const { order_id, payment_method, amount, transaction_code } = req.body;

    const order = await Order.findById(order_id);
    if (!order) {
      res.status(404).json({ message: 'Không tìm thấy đơn hàng' });
      return;
    }

    // Tạo payment
    const payment = await Payment.create({
      order_id,
      payment_method,
      amount,
      transaction_code,
      payment_date: new Date(),
      status: 'completed',
    });

    // Cập nhật order payment_status
    const totalAmount = order.total_amount;
    if (amount >= totalAmount) {
      order.payment_status = 'paid';
    } else if (amount > 0) {
      order.payment_status = 'partial';
    }
    await order.save();

    res.status(201).json({ data: payment });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy payment theo order
 * GET /api/payments/order/:orderId
 */
export const getPaymentByOrder = async (req: Request, res: Response): Promise<void> => {
  try {
    const payment = await Payment.findOne({ order_id: req.params.orderId })
      .sort({ created_at: -1 });

    if (!payment) {
      res.status(404).json({ message: 'Không tìm thấy thanh toán' });
      return;
    }

    res.json({ data: payment });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};
