import mongoose, { Schema, Document } from 'mongoose';

export interface IPetType extends Document {
  name: string;        // chó, mèo, thỏ, hamster...
  description?: string;
  is_active: boolean;
  created_at: Date;
  updated_at: Date;
}

const PetTypeSchema: Schema = new Schema(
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

export default mongoose.model<IPetType>('PetType', PetTypeSchema);
