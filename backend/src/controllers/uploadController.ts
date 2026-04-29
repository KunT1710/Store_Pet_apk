import { Request, Response } from 'express';
import multer from 'multer';
import path from 'path';
import fs from 'fs';
// @ts-ignore - cloudinary types
import { v2 as cloudinary } from 'cloudinary';
// @ts-ignore - multer-storage-cloudinary types
import { CloudinaryStorage } from 'multer-storage-cloudinary';

// Extend Express Request to include multer file
interface MulterRequest extends Request {
  file?: Express.Multer.File & { public_id?: string };
}

// Cấu hình Cloudinary
cloudinary.config({
  cloud_name: process.env.CLOUDINARY_CLOUD_NAME || '',
  api_key: process.env.CLOUDINARY_API_KEY || '',
  api_secret: process.env.CLOUDINARY_API_SECRET || '',
});

// Cấu hình multer với Cloudinary
const storage = new CloudinaryStorage({
  cloudinary: cloudinary,
  params: {
    folder: 'store_pet',
    allowed_formats: ['jpg', 'jpeg', 'png', 'gif', 'webp'],
    transformation: [{ width: 1000, height: 1000, crop: 'limit' }],
  } as any,
});

const upload = multer({ storage });

// Upload image
export const uploadImage = [
  upload.single('image'),
  (req: any, res: Response): void => {
    try {
      if (!req.file) {
        res.status(400).json({ message: 'Không có file được upload' });
        return;
      }

      const result = req.file.path; // Cloudinary URL
      res.json({
        data: {
          publicId: (req.file as any).public_id,
          url: result,
          secureUrl: result,
          format: req.file.mimetype,
          folder: 'store_pet',
        },
      });
    } catch (error: any) {
      res.status(500).json({ message: 'Lỗi upload', error: error.message });
    }
  },
];

// Upload avatar (crop square)
export const uploadAvatar = [
  upload.single('image'),
  (req: any, res: Response): void => {
    try {
      if (!req.file) {
        res.status(400).json({ message: 'Không có file được upload' });
        return;
      }

      res.json({
        data: {
          publicId: (req.file as any).public_id,
          url: req.file.path,
          secureUrl: req.file.path,
          format: req.file.mimetype,
          folder: 'store_pet/avatars',
        },
      });
    } catch (error: any) {
      res.status(500).json({ message: 'Lỗi upload', error: error.message });
    }
  },
];

// Upload pet image
export const uploadPetImage = [
  upload.single('image'),
  (req: any, res: Response): void => {
    try {
      if (!req.file) {
        res.status(400).json({ message: 'Không có file được upload' });
        return;
      }

      res.json({
        data: {
          publicId: (req.file as any).public_id,
          url: req.file.path,
          secureUrl: req.file.path,
          format: req.file.mimetype,
          folder: 'store_pet/pets',
        },
      });
    } catch (error: any) {
      res.status(500).json({ message: 'Lỗi upload', error: error.message });
    }
  },
];

// Upload product image
export const uploadProductImage = [
  upload.single('image'),
  (req: any, res: Response): void => {
    try {
      if (!req.file) {
        res.status(400).json({ message: 'Không có file được upload' });
        return;
      }

      res.json({
        data: {
          publicId: (req.file as any).public_id,
          url: req.file.path,
          secureUrl: req.file.path,
          format: req.file.mimetype,
          folder: 'store_pet/products',
        },
      });
    } catch (error: any) {
      res.status(500).json({ message: 'Lỗi upload', error: error.message });
    }
  },
];

// Delete image
export const deleteImage = async (req: Request, res: Response): Promise<void> => {
  try {
    const publicId = req.params.publicId as string;

    await cloudinary.uploader.destroy(publicId);

    res.json({ message: 'Xóa ảnh thành công' });
  } catch (error: any) {
    res.status(500).json({ message: 'Lỗi xóa ảnh', error: error.message });
  }
};
