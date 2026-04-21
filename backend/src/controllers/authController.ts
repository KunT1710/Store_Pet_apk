import { Request, Response } from 'express';
import bcrypt from 'bcryptjs';
import jwt from 'jsonwebtoken';
import User from '../models/User';
import Role from '../models/Role';
import Customer from '../models/Customer';
import { AuthRequest } from '../middleware/auth';

/**
 * Đăng ký tài khoản khách hàng
 * POST /api/auth/register
 */
export const register = async (req: Request, res: Response): Promise<void> => {
  try {
    const { full_name, email, phone, password } = req.body;

    // Kiểm tra email đã tồn tại
    const existingUser = await User.findOne({ email });
    if (existingUser) {
      res.status(409).json({ message: 'Email đã được đăng ký' });
      return;
    }

    // Lấy role customer
    let customerRole = await Role.findOne({ name: 'customer' });
    if (!customerRole) {
      customerRole = await Role.create({ name: 'customer', description: 'Khách hàng' });
    }

    // Hash password
    const salt = await bcrypt.genSalt(10);
    const hashedPassword = await bcrypt.hash(password, salt);

    // Tạo user
    const user = await User.create({
      role_id: customerRole._id,
      full_name,
      email,
      phone,
      password: hashedPassword,
    });

    // Tạo customer profile
    await Customer.create({
      user_id: user._id,
    });

    // Tạo token
    const token = generateToken(user._id.toString(), 'customer');

    res.status(201).json({
      message: 'Đăng ký thành công',
      token,
      user: {
        id: user._id,
        full_name: user.full_name,
        email: user.email,
        phone: user.phone,
        role: 'customer',
      },
    });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Đăng nhập
 * POST /api/auth/login
 */
export const login = async (req: Request, res: Response): Promise<void> => {
  try {
    const { email, password } = req.body;

    // Tìm user và populate role
    const user = await User.findOne({ email }).populate('role_id');
    if (!user) {
      res.status(401).json({ message: 'Email hoặc mật khẩu không chính xác' });
      return;
    }

    // Kiểm tra tài khoản active
    if (!user.is_active) {
      res.status(403).json({ message: 'Tài khoản đã bị khóa' });
      return;
    }

    // Kiểm tra password
    const isMatch = await bcrypt.compare(password, user.password);
    if (!isMatch) {
      res.status(401).json({ message: 'Email hoặc mật khẩu không chính xác' });
      return;
    }

    // Cập nhật last_login
    user.last_login = new Date();
    await user.save();

    const roleName = (user.role_id as any).name;
    const token = generateToken(user._id.toString(), roleName);

    res.json({
      message: 'Đăng nhập thành công',
      token,
      user: {
        id: user._id,
        full_name: user.full_name,
        email: user.email,
        phone: user.phone,
        avatar: user.avatar,
        role: roleName,
      },
    });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy thông tin user hiện tại
 * GET /api/auth/me
 */
export const getMe = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const user = await User.findById(req.user?.id)
      .select('-password')
      .populate('role_id');

    if (!user) {
      res.status(404).json({ message: 'Không tìm thấy user' });
      return;
    }

    res.json({ user });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Helper: Tạo JWT token
 */
const generateToken = (id: string, role: string): string => {
  const secret = process.env.JWT_SECRET || 'store_pet_jwt_secret_key_2026';
  const expiresIn = process.env.JWT_EXPIRES_IN || '7d';
  return jwt.sign({ id, role }, secret, { expiresIn } as jwt.SignOptions);
};
