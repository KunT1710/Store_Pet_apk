import { Request, Response } from 'express';
import Pet from '../models/Pet';
import PetType from '../models/PetType';
import PetBreed from '../models/PetBreed';
import PetMedicalRecord from '../models/PetMedicalRecord';
import Vaccination from '../models/Vaccination';
import Customer from '../models/Customer';
import { AuthRequest } from '../middleware/auth';

// ============================
// Helper: Lấy customer_id từ user
// ============================
const getCustomerId = async (userId: string): Promise<string | null> => {
  const customer = await Customer.findOne({ user_id: userId });
  return customer ? customer._id.toString() : null;
};

// ============================
// PET CRUD
// ============================

/**
 * Lấy danh sách pet (Admin)
 * GET /api/pets
 */
export const getPets = async (_req: Request, res: Response): Promise<void> => {
  try {
    const pets = await Pet.find()
      .populate('pet_type_id', 'name')
      .populate('pet_breed_id', 'name')
      .populate('customer_id', 'user_id')
      .sort({ created_at: -1 });
    res.json({ data: pets });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy danh sách pet của customer hiện tại
 * GET /api/pets/my
 */
export const getMyPets = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const customerId = await getCustomerId(req.user?.id || '');
    if (!customerId) {
      res.status(404).json({ message: 'Không tìm thấy thông tin khách hàng' });
      return;
    }

    const pets = await Pet.find({ customer_id: customerId, is_active: true })
      .populate('pet_type_id', 'name')
      .populate('pet_breed_id', 'name')
      .sort({ created_at: -1 });

    res.json({ data: pets });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy pet theo ID
 * GET /api/pets/:id
 */
export const getPetById = async (req: Request, res: Response): Promise<void> => {
  try {
    const pet = await Pet.findById(req.params.id)
      .populate('pet_type_id', 'name')
      .populate('pet_breed_id', 'name')
      .populate('customer_id');

    if (!pet) {
      res.status(404).json({ message: 'Không tìm thấy thú cưng' });
      return;
    }

    res.json({ data: pet });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Tạo pet mới
 * POST /api/pets
 */
export const createPet = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const customerId = await getCustomerId(req.user?.id || '');
    if (!customerId) {
      res.status(404).json({ message: 'Không tìm thấy thông tin khách hàng' });
      return;
    }

    const { pet_type_id, pet_breed_id, name, gender, date_of_birth, weight, color, health_status, notes, image } = req.body;

    const pet = await Pet.create({
      customer_id: customerId,
      pet_type_id,
      pet_breed_id,
      name,
      gender,
      date_of_birth,
      weight,
      color,
      health_status,
      notes,
      image,
      is_active: true,
    });

    res.status(201).json({ data: pet });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Cập nhật pet
 * PUT /api/pets/:id
 */
export const updatePet = async (req: Request, res: Response): Promise<void> => {
  try {
    const pet = await Pet.findByIdAndUpdate(
      req.params.id,
      req.body,
      { new: true, runValidators: true }
    );

    if (!pet) {
      res.status(404).json({ message: 'Không tìm thấy thú cưng' });
      return;
    }

    res.json({ data: pet });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Xóa pet (soft delete)
 * DELETE /api/pets/:id
 */
export const deletePet = async (req: Request, res: Response): Promise<void> => {
  try {
    const pet = await Pet.findByIdAndUpdate(
      req.params.id,
      { is_active: false },
      { new: true }
    );

    if (!pet) {
      res.status(404).json({ message: 'Không tìm thấy thú cưng' });
      return;
    }

    res.json({ message: 'Xóa thú cưng thành công' });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

// ============================
// PET TYPES & BREEDS
// ============================

/**
 * Lấy danh sách loại pet
 * GET /api/pet-types
 */
export const getPetTypes = async (_req: Request, res: Response): Promise<void> => {
  try {
    const types = await PetType.find({ is_active: true }).sort({ name: 1 });
    res.json({ data: types });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Lấy danh sách breed theo type
 * GET /api/pet-breeds?typeId=xxx
 */
export const getPetBreeds = async (req: Request, res: Response): Promise<void> => {
  try {
    const { typeId } = req.query;
    const query: any = typeId ? { pet_type_id: typeId as string, is_active: true } : { is_active: true };
    const breeds = await PetBreed.find(query).populate('pet_type_id', 'name').sort({ name: 1 });
    res.json({ data: breeds });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

// ============================
// MEDICAL RECORDS
// ============================

/**
 * Lấy hồ sơ y tế theo pet
 * GET /api/pet-medical-records?petId=xxx
 */
export const getMedicalRecords = async (req: Request, res: Response): Promise<void> => {
  try {
    const { petId } = req.query;
    if (!petId) {
      res.status(400).json({ message: 'Thiếu petId' });
      return;
    }

    const records = await PetMedicalRecord.find({ pet_id: petId as string })
      .populate('staff_id', 'user_id')
      .sort({ visit_date: -1 });

    res.json({ data: records });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Tạo hồ sơ y tế
 * POST /api/pet-medical-records
 */
export const createMedicalRecord = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const { pet_id, staff_id, visit_date, symptoms, diagnosis, treatment, notes } = req.body;

    const record = await PetMedicalRecord.create({
      pet_id,
      staff_id,
      visit_date,
      symptoms,
      diagnosis,
      treatment,
      notes,
    });

    res.status(201).json({ data: record });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

// ============================
// VACCINATIONS
// ============================

/**
 * Lấy danh sách tiêm chủng theo pet
 * GET /api/vaccinations?petId=xxx
 */
export const getVaccinations = async (req: Request, res: Response): Promise<void> => {
  try {
    const { petId } = req.query;
    if (!petId) {
      res.status(400).json({ message: 'Thiếu petId' });
      return;
    }

    const vaccinations = await Vaccination.find({ pet_id: petId as string }).sort({ vaccination_date: -1 });
    res.json({ data: vaccinations });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Tạo tiêm chủng
 * POST /api/vaccinations
 */
export const createVaccination = async (req: Request, res: Response): Promise<void> => {
  try {
    const vaccination = await Vaccination.create(req.body);
    res.status(201).json({ data: vaccination });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Cập nhật tiêm chủng
 * PUT /api/vaccinations/:id
 */
export const updateVaccination = async (req: Request, res: Response): Promise<void> => {
  try {
    const vaccination = await Vaccination.findByIdAndUpdate(
      req.params.id,
      req.body,
      { new: true, runValidators: true }
    );

    if (!vaccination) {
      res.status(404).json({ message: 'Không tìm thấy tiêm chủng' });
      return;
    }

    res.json({ data: vaccination });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};

/**
 * Xóa tiêm chủng
 * DELETE /api/vaccinations/:id
 */
export const deleteVaccination = async (req: Request, res: Response): Promise<void> => {
  try {
    const vaccination = await Vaccination.findByIdAndDelete(req.params.id);
    if (!vaccination) {
      res.status(404).json({ message: 'Không tìm thấy tiêm chủng' });
      return;
    }
    res.json({ message: 'Xóa tiêm chủng thành công' });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi server', error: error.message });
  }
};
