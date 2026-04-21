import mongoose, { Schema, Document, Types } from 'mongoose';

export interface ICustomer extends Document {
  user_id: Types.ObjectId;
  address?: string;
  date_of_birth?: Date;
  membership_level: string;
  loyalty_points: number;
  total_spent: number;
  created_at: Date;
  updated_at: Date;
}

const CustomerSchema: Schema = new Schema(
  {
    user_id: {
      type: Schema.Types.ObjectId,
      ref: 'User',
      required: true,
      unique: true,
    },
    address: {
      type: String,
      trim: true,
    },
    date_of_birth: {
      type: Date,
    },
    membership_level: {
      type: String,
      enum: ['bronze', 'silver', 'gold', 'platinum'],
      default: 'bronze',
    },
    loyalty_points: {
      type: Number,
      default: 0,
    },
    total_spent: {
      type: Number,
      default: 0,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

export default mongoose.model<ICustomer>('Customer', CustomerSchema);
