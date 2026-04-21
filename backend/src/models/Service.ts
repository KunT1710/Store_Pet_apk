import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IService extends Document {
  category_id: Types.ObjectId;
  name: string;
  description?: string;
  duration_minutes?: number;
  base_price: number;
  is_active: boolean;
  created_at: Date;
  updated_at: Date;
}

const ServiceSchema: Schema = new Schema(
  {
    category_id: {
      type: Schema.Types.ObjectId,
      ref: 'ServiceCategory',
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
    duration_minutes: {
      type: Number,
    },
    base_price: {
      type: Number,
      required: true,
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

ServiceSchema.index({ category_id: 1 });

export default mongoose.model<IService>('Service', ServiceSchema);
