import { Request, Response } from 'express';
import Service from '../models/Service';
import ServiceCategory from '../models/ServiceCategory';
import ServicePrice from '../models/ServicePrice';
import ServicePetType from '../models/ServicePetType';
import { AuthRequest } from '../middleware/auth';

// ============================
// SERVICE CRUD
// ============================

/**
 * Lấy danh sách dịch vụ
 * GET /api/services
 */
export const getServices = async (req: Request, res: Response): Promise<void> => {
  try {
    const { category, search } = req.query;
    let query: any = { is_active: true };

    if (category) query.category_id = category;
    if (search) {
      query.$or = [
        { name: { $regex: search, $options: 'i' } },
        { description: { $regex: search, $options: 'i' } },
      ];
    }

    const services = await Service.find(query)
      .populate('category_id', 'name')
      .sort({ name: 1 });

    res.json({ data: services });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy dịch vụ theo ID
 * GET /api/services/:id
 */
export const getServiceById = async (req: Request, res: Response): Promise<void> => {
  try {
    const service = await Service.findById(req.params.id)
      .populate('category_id', 'name');

    if (!service) {
      res.status(404).json({ message: 'Không tìm thấy dịch vụ' });
      return;
    }

    res.json({ data: service });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Tạo dịch vụ mới (Admin)
 * POST /api/services
 */
export const createService = async (req: Request, res: Response): Promise<void> => {
  try {
    const service = await Service.create(req.body);
    res.status(201).json({ data: service });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Cập nhật dịch vụ (Admin)
 * PUT /api/services/:id
 */
export const updateService = async (req: Request, res: Response): Promise<void> => {
  try {
    const service = await Service.findByIdAndUpdate(
      req.params.id,
      req.body,
      { new: true, runValidators: true }
    );

    if (!service) {
      res.status(404).json({ message: 'Không tìm thấy dịch vụ' });
      return;
    }

    res.json({ data: service });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Xóa dịch vụ (Admin)
 * DELETE /api/services/:id
 */
export const deleteService = async (req: Request, res: Response): Promise<void> => {
  try {
    const service = await Service.findByIdAndUpdate(
      req.params.id,
      { is_active: false },
      { new: true }
    );

    if (!service) {
      res.status(404).json({ message: 'Không tìm thấy dịch vụ' });
      return;
    }

    res.json({ message: 'Xóa dịch vụ thành công' });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

// ============================
// SERVICE CATEGORIES
// ============================

/**
 * Lấy danh sách danh mục dịch vụ
 * GET /api/service-categories
 */
export const getCategories = async (_req: Request, res: Response): Promise<void> => {
  try {
    const categories = await ServiceCategory.find({ is_active: true }).sort({ name: 1 });
    res.json({ data: categories });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

// ============================
// SERVICE PRICES
// ============================

/**
 * Lấy giá dịch vụ theo pet type
 * GET /api/service-prices?serviceId=xxx&petTypeId=xxx
 */
export const getServicePrices = async (req: Request, res: Response): Promise<void> => {
  try {
    const { serviceId, petTypeId } = req.query;
    const query: any = {};
    if (serviceId) query.service_id = serviceId;
    if (petTypeId) query.pet_type_id = petTypeId;

    const prices = await ServicePrice.find(query)
      .populate('service_id', 'name')
      .populate('pet_type_id', 'name');

    res.json({ data: prices });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

// ============================
// SERVICE PET TYPES
// ============================

/**
 * Lấy pet types hỗ trợ cho dịch vụ
 * GET /api/service-pet-types/:serviceId
 */
export const getServicePetTypes = async (req: Request, res: Response): Promise<void> => {
  try {
    const petTypes = await ServicePetType.find({ service_id: req.params.serviceId })
      .populate('pet_type_id', 'name');

    res.json({ data: petTypes });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};
