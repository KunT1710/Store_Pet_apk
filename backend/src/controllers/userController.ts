import { Request, Response } from 'express';
import User from '../models/User';
import Customer from '../models/Customer';
import Staff from '../models/Staff';
import bcrypt from 'bcryptjs';
import { AuthRequest } from '../middleware/auth';

// ============================
// CUSTOMERS
// ============================

/**
 * Lấy danh sách khách hàng
 * GET /api/customers
 */
export const getCustomers = async (_req: Request, res: Response): Promise<void> => {
  try {
    const customers = await Customer.find()
      .populate({
        path: 'user_id',
        select: 'full_name email phone avatar is_active created_at',
      })
      .sort({ created_at: -1 });

    res.json({ data: customers });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy khách hàng theo ID
 * GET /api/customers/:id
 */
export const getCustomerById = async (req: Request, res: Response): Promise<void> => {
  try {
    const customer = await Customer.findById(req.params.id)
      .populate({
        path: 'user_id',
        select: 'full_name email phone avatar is_active created_at',
      });

    if (!customer) {
      res.status(404).json({ message: 'Không tìm thấy khách hàng' });
      return;
    }

    res.json({ data: customer });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

// ============================
// STAFF
// ============================

/**
 * Lấy danh sách nhân viên
 * GET /api/staff
 */
export const getStaff = async (_req: Request, res: Response): Promise<void> => {
  try {
    const staff = await Staff.find()
      .populate({
        path: 'user_id',
        select: 'full_name email phone avatar is_active',
      })
      .sort({ created_at: -1 });

    res.json({ data: staff });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy nhân viên theo ID
 * GET /api/staff/:id
 */
export const getStaffById = async (req: Request, res: Response): Promise<void> => {
  try {
    const staff = await Staff.findById(req.params.id)
      .populate({
        path: 'user_id',
        select: 'full_name email phone avatar is_active',
      });

    if (!staff) {
      res.status(404).json({ message: 'Không tìm thấy nhân viên' });
      return;
    }

    res.json({ data: staff });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Cập nhật nhân viên
 * PUT /api/staff/:id
 */
export const updateStaff = async (req: Request, res: Response): Promise<void> => {
  try {
    const staff = await Staff.findByIdAndUpdate(
      req.params.id,
      req.body,
      { new: true, runValidators: true }
    );

    if (!staff) {
      res.status(404).json({ message: 'Không tìm thấy nhân viên' });
      return;
    }

    res.json({ data: staff });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Toggle trạng thái hoạt động của nhân viên
 * PUT /api/staff/:id/toggle-active
 */
export const toggleStaffActive = async (req: Request, res: Response): Promise<void> => {
  try {
    const staff = await Staff.findById(req.params.id);
    if (!staff) {
      res.status(404).json({ message: 'Không tìm thấy nhân viên' });
      return;
    }

    staff.is_working = !staff.is_working;
    await staff.save();

    res.json({ data: staff });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

// ============================
// PROFILE
// ============================

/**
 * Cập nhật profile
 * PUT /api/auth/profile
 */
export const updateProfile = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const { full_name, phone, avatar, address, date_of_birth } = req.body;

    const user = await User.findByIdAndUpdate(
      req.user?.id,
      { full_name, phone, avatar },
      { new: true, runValidators: true }
    );

    if (!user) {
      res.status(404).json({ message: 'Không tìm thấy user' });
      return;
    }

    // Cập nhật customer nếu có
    const customer = await Customer.findOne({ user_id: req.user?.id });
    if (customer && address) {
      customer.address = address;
      customer.date_of_birth = date_of_birth;
      await customer.save();
    }

    res.json({ data: user });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Đổi mật khẩu
 * PUT /api/auth/change-password
 */
export const changePassword = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const { oldPassword, newPassword } = req.body;

    const user = await User.findById(req.user?.id);
    if (!user) {
      res.status(404).json({ message: 'Không tìm thấy user' });
      return;
    }

    // Kiểm tra mật khẩu cũ
    const isMatch = await bcrypt.compare(oldPassword, user.password);
    if (!isMatch) {
      res.status(400).json({ message: 'Mật khẩu cũ không đúng' });
      return;
    }

    // Hash mật khẩu mới
    const salt = await bcrypt.genSalt(10);
    const hashedPassword = await bcrypt.hash(newPassword, salt);

    user.password = hashedPassword;
    await user.save();

    res.json({ message: 'Đổi mật khẩu thành công' });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Đăng xuất
 * POST /api/auth/logout
 */
export const logout = async (_req: Request, res: Response): Promise<void> => {
  try {
    // JWT là stateless nên không cần xử lý phía server
    // Client sẽ tự xóa token
    res.json({ message: 'Đăng xuất thành công' });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};
