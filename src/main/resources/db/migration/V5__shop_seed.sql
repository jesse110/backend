-- Add basic pricing + cover placeholders for existing seed books.
UPDATE books
SET price_cents = CASE
    WHEN isbn = '9787111128069' THEN 8800
    WHEN isbn = '9787115428028' THEN 6900
    ELSE price_cents
  END,
  cover_image_url = CASE
    WHEN isbn = '9787111128069' THEN 'https://placehold.co/300x420?text=Java'
    WHEN isbn = '9787115428028' THEN 'https://placehold.co/300x420?text=Spring'
    ELSE cover_image_url
  END
WHERE price_cents = 0 OR cover_image_url IS NULL;

