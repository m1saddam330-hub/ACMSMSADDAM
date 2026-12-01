CREATE TABLE currencies (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code TEXT NOT NULL UNIQUE, name TEXT NOT NULL, symbol TEXT NOT NULL
);

CREATE TABLE exchange_rates (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    from_currency TEXT NOT NULL, to_currency TEXT NOT NULL,
    rate NUMERIC(14,6) NOT NULL,
    effective_date DATE NOT NULL,
    UNIQUE(from_currency, to_currency, effective_date)
);

INSERT INTO currencies (code, name, symbol) VALUES
    ('SAR','ريال سعودي','ر.س'), ('AED','درهم إماراتي','د.إ'),
    ('USD','دولار أمريكي','$'), ('EUR','يورو','€');