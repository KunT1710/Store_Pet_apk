import { Request, Response } from 'express';
import Appointment from '../models/Appointment';
import AppointmentService from '../models/AppointmentService';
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
// APPOINTMENTS
// ============================

/**
 * Lấy danh sách lịch hẹn
 * GET /api/appointments
 */
export const getAppointments = async (req: Request, res: Response): Promise<void> => {
  try {
    const { status, date, staffId } = req.query;
    let query: any = {};

    if (status) query.status = status;
    if (date) {
      const startOfDay = new Date(date as string);
      startOfDay.setHours(0, 0, 0, 0);
      const endOfDay = new Date(startOfDay);
      endOfDay.setDate(endOfDay.getDate() + 1);
      query.appointment_date = { $gte: startOfDay, $lt: endOfDay };
    }
    if (staffId) query.staff_id = staffId;

    const appointments = await Appointment.find(query)
      .populate('customer_id', 'user_id')
      .populate('pet_id', 'name')
      .populate('staff_id', 'user_id')
      .sort({ appointment_date: -1, appointment_time: -1 });

    res.json({ data: appointments });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy lịch hẹn của customer hiện tại
 * GET /api/appointments/my
 */
export const getMyAppointments = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const customerId = await getCustomerId(req.user?.id || '');
    if (!customerId) {
      res.status(404).json({ message: 'Không tìm thấy thông tin khách hàng' });
      return;
    }

    const appointments = await Appointment.find({ customer_id: customerId })
      .populate('pet_id', 'name image')
      .populate('staff_id', 'user_id')
      .sort({ appointment_date: -1, appointment_time: -1 });

    res.json({ data: appointments });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy lịch hẹn theo ID
 * GET /api/appointments/:id
 */
export const getAppointmentById = async (req: Request, res: Response): Promise<void> => {
  try {
    const appointment = await Appointment.findById(req.params.id)
      .populate('customer_id')
      .populate('pet_id')
      .populate('staff_id', 'user_id');

    if (!appointment) {
      res.status(404).json({ message: 'Không tìm thấy lịch hẹn' });
      return;
    }

    // Lấy services của appointment
    const services = await AppointmentService.find({ appointment_id: appointment._id })
      .populate('service_id', 'name price');

    res.json({ data: { ...appointment.toObject(), services } });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Tạo lịch hẹn mới
 * POST /api/appointments
 */
export const createAppointment = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const customerId = await getCustomerId(req.user?.id || '');
    if (!customerId) {
      res.status(404).json({ message: 'Không tìm thấy thông tin khách hàng' });
      return;
    }

    const { pet_id, appointment_date, appointment_time, notes, services } = req.body;

    // Tạo appointment
    const appointment = await Appointment.create({
      customer_id: customerId,
      pet_id,
      appointment_date,
      appointment_time,
      notes,
      status: 'pending',
    });

    // Tạo appointment services nếu có
    if (services && services.length > 0) {
      const appointmentServices = services.map((s: any) => ({
        appointment_id: appointment._id,
        service_id: s.service_id,
        price: s.price,
        quantity: s.quantity || 1,
      }));
      await AppointmentService.insertMany(appointmentServices);
    }

    const populated = await Appointment.findById(appointment._id)
      .populate('pet_id', 'name')
      .populate('staff_id', 'user_id');

    res.status(201).json({ data: populated });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Cập nhật lịch hẹn
 * PUT /api/appointments/:id
 */
export const updateAppointment = async (req: Request, res: Response): Promise<void> => {
  try {
    const appointment = await Appointment.findByIdAndUpdate(
      req.params.id,
      req.body,
      { new: true, runValidators: true }
    );

    if (!appointment) {
      res.status(404).json({ message: 'Không tìm thấy lịch hẹn' });
      return;
    }

    res.json({ data: appointment });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Cập nhật trạng thái lịch hẹn
 * PUT /api/appointments/:id/status
 */
export const updateAppointmentStatus = async (req: Request, res: Response): Promise<void> => {
  try {
    const { status } = req.body;
    const validStatuses = ['pending', 'confirmed', 'in_progress', 'completed', 'cancelled'];

    if (!validStatuses.includes(status)) {
      res.status(400).json({ message: 'Trạng thái không hợp lệ' });
      return;
    }

    const appointment = await Appointment.findByIdAndUpdate(
      req.params.id,
      { status },
      { new: true }
    );

    if (!appointment) {
      res.status(404).json({ message: 'Không tìm thấy lịch hẹn' });
      return;
    }

    res.json({ data: appointment });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Hủy lịch hẹn
 * PUT /api/appointments/:id/cancel
 */
export const cancelAppointment = async (req: Request, res: Response): Promise<void> => {
  try {
    const { reason } = req.body;

    const appointment = await Appointment.findByIdAndUpdate(
      req.params.id,
      { status: 'cancelled', notes: reason || '' },
      { new: true }
    );

    if (!appointment) {
      res.status(404).json({ message: 'Không tìm thấy lịch hẹn' });
      return;
    }

    res.json({ data: appointment });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

// ============================
// APPOINTMENT SERVICES
// ============================

/**
 * Lấy services của appointment
 * GET /api/appointments/:id/services
 */
export const getAppointmentServices = async (req: Request, res: Response): Promise<void> => {
  try {
    const services = await AppointmentService.find({ appointment_id: req.params.id })
      .populate('service_id', 'name price duration');

    res.json({ data: services });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Thêm service vào appointment
 * POST /api/appointments/:id/services
 */
export const addServiceToAppointment = async (req: Request, res: Response): Promise<void> => {
  try {
    const { service_id, price, quantity } = req.body;

    const appointmentService = await AppointmentService.create({
      appointment_id: req.params.id as string,
      service_id,
      price,
      quantity: quantity || 1,
    } as any);

    res.status(201).json({ data: appointmentService });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

// ============================
// AVAILABILITY
// ============================

/**
 * Lấy slot trống
 * GET /api/appointments/available-slots?date=xxx&serviceId=xxx
 */
export const getAvailableSlots = async (req: Request, res: Response): Promise<void> => {
  try {
    const { date, serviceId } = req.query;

    // Tạo danh sách giờ làm việc (8:00 - 18:00, mỗi slot 1 tiếng)
    const slots = ['08:00', '09:00', '10:00', '11:00', '13:00', '14:00', '15:00', '16:00', '17:00'];

    // Lấy các lịch hẹn đã có trong ngày
    const bookedAppointments = await Appointment.find({
      appointment_date: new Date(date as string),
      status: { $ne: 'cancelled' },
    }).select('appointment_time');

    const bookedSlots = bookedAppointments.map((a) => a.appointment_time);
    const availableSlots = slots.filter((s) => !bookedSlots.includes(s));

    res.json({ data: availableSlots });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy lịch hẹn của staff
 * GET /api/appointments/staff/:staffId?date=xxx
 */
export const getStaffAppointments = async (req: Request, res: Response): Promise<void> => {
  try {
    const { date } = req.query;
    let query: any = { staff_id: req.params.staffId };

    if (date) {
      query.appointment_date = new Date(date as string);
    }

    const appointments = await Appointment.find(query)
      .populate('pet_id', 'name')
      .populate('customer_id', 'user_id')
      .sort({ appointment_time: 1 });

    res.json({ data: appointments });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy số lịch hẹn hôm nay
 * GET /api/appointments/today/count
 */
export const getTodayAppointmentsCount = async (_req: Request, res: Response): Promise<void> => {
  try {
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const tomorrow = new Date(today);
    tomorrow.setDate(tomorrow.getDate() + 1);

    const count = await Appointment.countDocuments({
      appointment_date: { $gte: today, $lt: tomorrow },
      status: { $ne: 'cancelled' },
    });

    res.json({ data: count });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};
