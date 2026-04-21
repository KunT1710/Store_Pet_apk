import mongoose, { Schema, Document } from 'mongoose';

export interface IServiceCategory extends Document {
  name: string;        // grooming, khám bệnh, tiêm phòng, spa, lưu trú
  description?: string;
  is_active: boolean;
  created_at: Date;
  updated_at: Date;
}

const ServiceCategorySchema: Schema = new Schema(
  {
    name: {
      type: String,
      required: true,
      unique: true,
      trim: true,
    },
    description: {
      type: String,
      trim: true,
    },
    is_active: {
      type: Boolean,
      default: true,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

export default mongoose.model<IServiceCategory>('ServiceCategory', ServiceCategorySchema);
