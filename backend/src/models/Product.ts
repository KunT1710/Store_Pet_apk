import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IProduct extends Document {
  category_id: Types.ObjectId;
  name: string;
  description?: string;
  price: number;
  stock_quantity: number;
  image?: string;
  is_active: boolean;
  created_at: Date;
  updated_at: Date;
}

const ProductSchema: Schema = new Schema(
  {
    category_id: {
      type: Schema.Types.ObjectId,
      ref: 'ProductCategory',
      required: true,
    },
    name: {
      type: String,
      required: true,
      trim: true,
    },
    description: {
      type: String,
      trim: true,
    },
    price: {
      type: Number,
      required: true,
    },
    stock_quantity: {
      type: Number,
      required: true,
      default: 0,
    },
    image: {
      type: String,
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

ProductSchema.index({ category_id: 1 });

export default mongoose.model<IProduct>('Product', ProductSchema);
