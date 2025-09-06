-- Insert sample categories
INSERT INTO categoria (nome, descricao) VALUES 
('Ficção', 'Livros de ficção e literatura'),
('Técnico', 'Livros técnicos e educacionais'),
('Romance', 'Livros de romance e relacionamentos'),
('Aventura', 'Livros de aventura e ação'),
('Biografia', 'Biografias e autobiografias');

-- Insert sample books with category relationships
INSERT INTO livro (titulo, autor, ano, genero, editora, numero_paginas, categoria_id) VALUES 
('1984', 'George Orwell', 1949, 'Distopia', 'Secker & Warburg', 328, 1),
('Clean Code', 'Robert Martin', 2008, 'Programação', 'Prentice Hall', 464, 2),
('Dom Casmurro', 'Machado de Assis', 1899, 'Romance', 'Garnier', 256, 3),
('O Senhor dos Anéis', 'J.R.R. Tolkien', 1954, 'Fantasia', 'Allen & Unwin', 1216, 4),
('Steve Jobs', 'Walter Isaacson', 2011, 'Biografia', 'Simon & Schuster', 656, 5);
