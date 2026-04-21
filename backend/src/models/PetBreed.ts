import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IPetBreed extends Document {
  pet_type_id: Types.ObjectId;
  name: string;        // poodle, corgi, British Shorthair...
  description?: string;
  is_active: boolean;
  created_at: Date;
  updated_at: Date;
}

const PetBreedSchema: Schema = new Schema(
  {
    pet_type_id: {
      type: Schema.Types.ObjectId,
      ref: 'PetType',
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
    is_active: {
      type: Boolean,
      default: true,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

// Compound index: breed name unique per pet type
PetBreedSchema.index({ pet_type_id: 1, name: 1 }, { unique: true });

export default mongoose.model<IPetBreed>('PetBreed', PetBreedSchema);
