import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IServicePetType extends Document {
  service_id: Types.ObjectId;
  pet_type_id: Types.ObjectId;
  created_at: Date;
  updated_at: Date;
}

const ServicePetTypeSchema: Schema = new Schema(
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
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

// Many-to-many junction: each pair must be unique
ServicePetTypeSchema.index({ service_id: 1, pet_type_id: 1 }, { unique: true });

export default mongoose.model<IServicePetType>('ServicePetType', ServicePetTypeSchema);
