local key = KEYS[1]
local value = ARGV[1]

local exists = redis.call("EXISTS", key)

if exists == 0 then
    return 0
end

local storedVal = redis.call("GET", key);

if value ~= storedVal then
    return 0;
end

return 1;
