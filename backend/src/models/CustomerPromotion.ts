import mongoose, { Schema, Document, Types } from 'mongoose';

export interface ICustomerPromotion extends Document {
  customer_id: Types.ObjectId;
  promotion_id: Types.ObjectId;
  is_used: boolean;
  used_at?: Date;
  created_at: Date;
  updated_at: Date;
}

const CustomerPromotionSchema: Schema = new Schema(
  {
    customer_id: {
      type: Schema.Types.ObjectId,
      ref: 'Customer',
      required: true,
    },
    promotion_id: {
      type: Schema.Types.ObjectId,
      ref: 'Promotion',
      required: true,
    },
    is_used: {
      type: Boolean,
      default: false,
    },
    used_at: {
      type: Date,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

CustomerPromotionSchema.index({ customer_id: 1 });
CustomerPromotionSchema.index({ promotion_id: 1 });

export default mongoose.model<ICustomerPromotion>('CustomerPromotion', CustomerPromotionSchema);
