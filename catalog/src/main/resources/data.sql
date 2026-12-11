CREATE TABLE IF NOT EXISTS menu_seed (version integer PRIMARY KEY);
WITH first_run AS (INSERT INTO menu_seed VALUES(1) ON CONFLICT DO NOTHING RETURNING version),
cats AS (INSERT INTO category(name) SELECT n FROM first_run CROSS JOIN (VALUES ('Закуски'),('Основные блюда'),('Десерты')) v(n) RETURNING id,name)
INSERT INTO dish(category_id,name,description,price)
SELECT cats.id,v.n,v.d,v.p FROM cats JOIN (VALUES
('Закуски','Печёная свёкла','Мягкий сыр, рукола и грецкий орех',390),
('Закуски','Тост с томатами','Хлеб на закваске, базилик и оливковое масло',320),
('Основные блюда','Ризотто с грибами','Арборио, вешенки и выдержанный сыр',620),
('Основные блюда','Форель из печи','Картофельный крем и соус с укропом',890),
('Десерты','Груша в пряном сиропе','Ванильный крем и миндальная крошка',360)
) v(cat,n,d,p) ON v.cat=cats.name;