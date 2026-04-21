import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IReview extends Document {
  customer_id: Types.ObjectId;
  service_id: Types.ObjectId;
  pet_id?: Types.ObjectId;
  rating: number;
  comment?: string;
  created_at: Date;
  updated_at: Date;
}

const ReviewSchema: Schema = new Schema(
  {
    customer_id: {
      type: Schema.Types.ObjectId,
      ref: 'Customer',
      required: true,
    },
    service_id: {
      type: Schema.Types.ObjectId,
      ref: 'Service',
      required: true,
    },
    pet_id: {
      type: Schema.Types.ObjectId,
      ref: 'Pet',
    },
    rating: {
      type: Number,
      required: true,
      min: 1,
      max: 5,
    },
    comment: {
      type: String,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

ReviewSchema.index({ customer_id: 1 });
ReviewSchema.index({ service_id: 1 });
ReviewSchema.index({ pet_id: 1 });

export default mongoose.model<IReview>('Review', ReviewSchema);
