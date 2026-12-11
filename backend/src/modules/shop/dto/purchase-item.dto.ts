import { IsUUID } from 'class-validator';

export class PurchaseItemDto {
  @IsUUID()
  requestId: string;
}
