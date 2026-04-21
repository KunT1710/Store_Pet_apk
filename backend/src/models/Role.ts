import mongoose, { Schema, Document } from 'mongoose';

export interface IRole extends Document {
  name: string;        // admin, staff, customer
  description?: string;
  is_active: boolean;
  created_at: Date;
  updated_at: Date;
}

const RoleSchema: Schema = new Schema(
  {
    name: {
      type: String,
      required: true,
      unique: true,
      trim: true,
      enum: ['admin', 'staff', 'customer'],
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

export default mongoose.model<IRole>('Role', RoleSchema);
