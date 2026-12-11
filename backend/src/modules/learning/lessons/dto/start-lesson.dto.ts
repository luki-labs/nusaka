import { IsUUID } from 'class-validator';

export class StartLessonDto {
  @IsUUID()
  requestId: string;
}
