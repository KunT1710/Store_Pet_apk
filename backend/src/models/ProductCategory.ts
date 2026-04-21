import mongoose, { Schema, Document } from 'mongoose';

export interface IProductCategory extends Document {
  name: string;        // thức ăn, phụ kiện, đồ chơi, thuốc
  description?: string;
  is_active: boolean;
  created_at: Date;
  updated_at: Date;
}

const ProductCategorySchema: Schema = new Schema(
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

export default mongoose.model<IProductCategory>('ProductCategory', ProductCategorySchema);
