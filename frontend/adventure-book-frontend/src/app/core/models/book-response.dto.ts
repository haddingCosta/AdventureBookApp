export interface BookResponseDto {
    // Unique identifier of the imported book
    id: number;
    
    // Title of the adventure book
    title: string;

    // Description of the book (optional)
    description?: string;

    // Author of the adventure book
    author: string;

    // Publication status flag
    isPublished: boolean;

    // Creation timestamp
    createdAt: string;
}

export interface PageResponse<T> {
    content: T[];
    totalElements: number;
    totalPages: number;
    size: number;
    number: number;
}