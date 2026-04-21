import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IServicePrice extends Document {
  service_id: Types.ObjectId;
  pet_type_id: Types.ObjectId;
  min_weight?: number;
  max_weight?: number;
  price: number;
  description?: string;
  created_at: Date;
  updated_at: Date;
}

const ServicePriceSchema: Schema = new Schema(
  {
    service_id: {
      type: Schema.Types.ObjectId,
      ref: 'Service',
      required: true,
    },
    pet_type_id: {
      type: Schema.Types.ObjectId,
      ref: 'PetType',
      required: true,
    },
    min_weight: {
      type: Number,
    },
    max_weight: {
      type: Number,
    },
    price: {
      type: Number,
      required: true,
    },
    description: {
      type: String,
      trim: true,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

ServicePriceSchema.index({ service_id: 1, pet_type_id: 1 });

export default mongoose.model<IServicePrice>('ServicePrice', ServicePriceSchema);
