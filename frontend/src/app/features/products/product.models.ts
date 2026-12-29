export interface Product {
  id: string;
  categoryId: string;
  categoryName: string;
  sku: string;
  name: string;
  description: string | null;
  unitPrice: number;
  stock: number;
  active: boolean;
  version: number;
}

export interface ProductPage {
  content: Product[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ProductWrite {
  categoryId: string;
  sku: string;
  name: string;
  description: string | null;
  unitPrice: number;
}
