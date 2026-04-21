import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IPromotionTarget extends Document {
  promotion_id: Types.ObjectId;
  target_type: string;   // customer, pet, pet_type, service, order
  target_id: Types.ObjectId;
  created_at: Date;
  updated_at: Date;
}

const PromotionTargetSchema: Schema = new Schema(
  {
    promotion_id: {
      type: Schema.Types.ObjectId,
      ref: 'Promotion',
      required: true,
    },
    target_type: {
      type: String,
      enum: ['customer', 'pet', 'pet_type', 'service', 'order'],
      required: true,
    },
    target_id: {
      type: Schema.Types.ObjectId,
      required: true,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

PromotionTargetSchema.index({ promotion_id: 1 });
PromotionTargetSchema.index({ target_type: 1, target_id: 1 });

export default mongoose.model<IPromotionTarget>('PromotionTarget', PromotionTargetSchema);
