import mongoose, { Schema, Document } from 'mongoose';

export interface IPromotion extends Document {
  code: string;
  name: string;
  description?: string;
  discount_type: string;    // percentage | fixed
  discount_value: number;
  min_order_value?: number;
  max_discount_amount?: number;
  start_date: Date;
  end_date: Date;
  usage_limit?: number;
  used_count: number;
  is_active: boolean;
  created_at: Date;
  updated_at: Date;
}

const PromotionSchema: Schema = new Schema(
  {
    code: {
      type: String,
      required: true,
      unique: true,
      uppercase: true,
      trim: true,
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
    discount_type: {
      type: String,
      enum: ['percentage', 'fixed'],
      required: true,
    },
    discount_value: {
      type: Number,
      required: true,
    },
    min_order_value: {
      type: Number,
    },
    max_discount_amount: {
      type: Number,
    },
    start_date: {
      type: Date,
      required: true,
    },
    end_date: {
      type: Date,
      required: true,
    },
    usage_limit: {
      type: Number,
    },
    used_count: {
      type: Number,
      default: 0,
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

export default mongoose.model<IPromotion>('Promotion', PromotionSchema);
