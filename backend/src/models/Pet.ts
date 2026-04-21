import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IPet extends Document {
  customer_id: Types.ObjectId;
  pet_type_id: Types.ObjectId;
  pet_breed_id?: Types.ObjectId;
  name: string;
  gender: string;
  date_of_birth?: Date;
  weight?: number;
  color?: string;
  health_status?: string;
  notes?: string;
  image?: string;
  is_active: boolean;
  created_at: Date;
  updated_at: Date;
}

const PetSchema: Schema = new Schema(
  {
    customer_id: {
      type: Schema.Types.ObjectId,
      ref: 'Customer',
      required: true,
    },
    pet_type_id: {
      type: Schema.Types.ObjectId,
      ref: 'PetType',
      required: true,
    },
    pet_breed_id: {
      type: Schema.Types.ObjectId,
      ref: 'PetBreed',
    },
    name: {
      type: String,
      required: true,
      trim: true,
    },
    gender: {
      type: String,
      enum: ['male', 'female', 'unknown'],
      default: 'unknown',
    },
    date_of_birth: {
      type: Date,
    },
    weight: {
      type: Number,
    },
    color: {
      type: String,
      trim: true,
    },
    health_status: {
      type: String,
      trim: true,
    },
    notes: {
      type: String,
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

PetSchema.index({ customer_id: 1 });

export default mongoose.model<IPet>('Pet', PetSchema);
